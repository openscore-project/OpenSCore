use std::sync::{
    Arc,
    atomic::{AtomicU64, Ordering},
};

use tokio::{
    select,
    sync::{Mutex, Semaphore, mpsc, watch},
    task::JoinHandle,
};
use tracing::{Instrument, debug_span, trace};

use crate::{
    api::{
        device,
        settings::{SettingId, Value},
    },
    devices::soundcore::common::packet,
};

use super::{
    packet_manager::PacketManager, settings_manager::SettingsManager, state_modifier::StateModifier,
};

pub mod ambient_sound_mode_cycle;
mod ambient_sound_mode_cycle_tws;
pub mod auto_power_off;
pub mod button_configuration;
pub mod case_battery_level;
pub mod dual_battery;
pub mod dual_battery_level;
pub mod dual_connections;
pub mod equalizer;
pub mod flag;
pub mod limit_high_volume;
pub mod reset_button_configuration;
pub mod serial_number_and_dual_firmware_version;
pub mod serial_number_and_firmware_version;
pub mod single_battery;
pub mod single_battery_level;
pub mod sound_modes;
pub mod sound_modes_v2;
pub mod tws_status;

pub struct ModuleCollection<StateType> {
    pub setting_manager: SettingsManager<StateType>,
    pub packet_handlers: PacketManager<StateType>,
    pub state_modifiers: Vec<Box<dyn StateModifier<StateType> + Send + Sync>>,
    /// Serializes setting changes so that two quick changes cannot interleave and leave the
    /// state with the older value.
    set_values_lock: Mutex<()>,
    /// Incremented whenever a setting change starts, so that state updates requested before
    /// the change can be recognized as stale and discarded.
    set_values_generation: AtomicU64,
}

impl<T> Default for ModuleCollection<T> {
    fn default() -> Self {
        Self {
            setting_manager: Default::default(),
            packet_handlers: Default::default(),
            state_modifiers: Default::default(),
            set_values_lock: Mutex::new(()),
            set_values_generation: AtomicU64::new(0),
        }
    }
}

impl<StateType> ModuleCollection<StateType>
where
    StateType: Clone,
{
    pub async fn set_setting_values(
        &self,
        state_sender: &watch::Sender<StateType>,
        setting_values: impl IntoIterator<Item = (SettingId, Value)>,
    ) -> device::Result<()> {
        let _guard = self.set_values_lock.lock().await;
        self.set_values_generation.fetch_add(1, Ordering::SeqCst);
        let mut target_state = state_sender.borrow().clone();
        for (setting_id, value) in setting_values {
            self.setting_manager
                .set(&mut target_state, &setting_id, value)
                .await
                .unwrap()
                .map_err(|err| err.into_settings_error(setting_id))?;
        }
        for modifier in &self.state_modifiers {
            modifier.move_to_state(state_sender, &target_state).await?;
        }
        Ok(())
    }

    pub fn set_values_generation(&self) -> u64 {
        self.set_values_generation.load(Ordering::SeqCst)
    }

    /// Applies a state update packet unless a setting change has started since [generation]
    /// was read. In that case the packet may describe the state from before the change, so
    /// applying it would revert the change on screen until the next update arrives.
    pub async fn handle_state_update_if_current(
        &self,
        state_sender: &watch::Sender<StateType>,
        generation: u64,
        packet: &packet::Inbound,
    ) -> device::Result<()> {
        let _guard = self.set_values_lock.lock().await;
        if self.set_values_generation.load(Ordering::SeqCst) != generation {
            tracing::debug!("discarding state update superseded by a setting change");
            return Ok(());
        }
        self.packet_handlers.handle(state_sender, packet).await
    }
}

pub trait ModuleCollectionSpawnPacketHandlerExt<T> {
    async fn spawn_packet_handler(
        &self,
        state_sender: watch::Sender<T>,
        packet_receiver: mpsc::Receiver<packet::Inbound>,
        exit_signal: Arc<Semaphore>,
    ) -> JoinHandle<()>
    where
        T: 'static + Send + Sync;
}

impl<T> ModuleCollectionSpawnPacketHandlerExt<T> for Arc<ModuleCollection<T>> {
    async fn spawn_packet_handler(
        &self,
        state_sender: watch::Sender<T>,
        mut packet_receiver: mpsc::Receiver<packet::Inbound>,
        exit_signal: Arc<Semaphore>,
    ) -> JoinHandle<()>
    where
        T: 'static + Send + Sync,
    {
        let module_collection = self.clone();
        let state_sender = state_sender.clone();
        while let Ok(packet) = packet_receiver.try_recv() {
            match module_collection
                .packet_handlers
                .handle(&state_sender, &packet)
                .await
            {
                Ok(()) => (),
                Err(err) => {
                    tracing::warn!("error handling packet: {packet:?}, error: {err:?}");
                }
            }
        }
        tokio::spawn(
            async move {
                trace!("started receiving");
                loop {
                    select! {
                        maybe_packet = packet_receiver.recv() => {
                            if let Some(packet) = maybe_packet {
                                match module_collection
                                    .packet_handlers
                                    .handle(&state_sender, &packet)
                                    .await
                                {
                                    Ok(()) => (),
                                    Err(err) => {
                                        tracing::warn!("error handling packet: {packet:?}, error: {err:?}");
                                    }
                                }
                            }
                        }
                        _ = exit_signal.acquire() => break,
                    }
                }
                trace!("done receiving");
            }
            .instrument(debug_span!(
                "ModuleCollectionSpawnPacketHandlerExt::spawn_packet_handler"
            )),
        )
    }
}
