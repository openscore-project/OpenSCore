package com.openscoreproject.openscore.features.soundcoredevice.service

import com.openscoreproject.openscore.lib.bindings.ConnectionStatusCallback
import com.openscoreproject.openscore.lib.bindings.NotificationCallback
import com.openscoreproject.openscore.lib.bindings.OpenScq30Device
import com.openscoreproject.openscore.lib.wrapper.ConnectionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class DeviceConnectionManager(val device: OpenScq30Device, val deviceName: String? = null) : AutoCloseable {
    val connectionStatusFlow = MutableStateFlow(ConnectionStatus.Connected)

    val watchForChangeNotification = MutableStateFlow(0)

    init {
        device.setConnectionStatusCallback(
            object : ConnectionStatusCallback {
                override fun onChange(connectionStatus: ConnectionStatus) {
                    connectionStatusFlow.value = connectionStatus
                }
            },
        )
        device.setWatchForChangesCallback(
            object : NotificationCallback {
                override fun onNotify() {
                    watchForChangeNotification.update { it + 1 }
                }
            },
        )
    }

    override fun close() {
        device.close()
    }
}
