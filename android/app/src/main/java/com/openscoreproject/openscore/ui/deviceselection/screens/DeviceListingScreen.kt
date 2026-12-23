package com.openscoreproject.openscore.ui.deviceselection.screens

import android.bluetooth.BluetoothManager
import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.openscoreproject.openscore.R
import com.openscoreproject.openscore.lib.bindings.translateDeviceModel
import com.openscoreproject.openscore.lib.wrapper.PairedDevice
import com.openscoreproject.openscore.ui.deviceselection.components.DetectedSoundcoreDevices
import com.openscoreproject.openscore.ui.soundcore.ChevronRight
import com.openscoreproject.openscore.ui.soundcore.SoundcoreCard
import com.openscoreproject.openscore.ui.theme.OpenSCQ30Theme
import com.openscoreproject.openscore.ui.utils.Loading
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceListingScreen(
    devices: List<PairedDevice>?,
    onRefreshClick: () -> Unit = {},
    onInfoClick: () -> Unit = {},
    onDeviceClick: (PairedDevice) -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onUnpair: (PairedDevice) -> Unit = {},
    onAddDeviceClick: () -> Unit = {},
    onQuickAdd: (macAddress: String, model: String) -> Unit = { _, _ -> },
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground,
                ),
                title = {
                    Text(
                        text = stringResource(id = R.string.app_name),
                        fontWeight = FontWeight.Bold,
                    )
                },
                actions = {
                    IconButton(onClick = onInfoClick) {
                        Icon(
                            painter = painterResource(R.drawable.info_24px),
                            contentDescription = stringResource(id = R.string.info),
                        )
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            painter = painterResource(R.drawable.settings_24px),
                            contentDescription = stringResource(id = R.string.settings),
                        )
                    }
                },
            )
        },
        content = { innerPadding ->
            val pullToRefreshState = rememberPullToRefreshState()
            val scope = rememberCoroutineScope()
            PullToRefreshBox(
                modifier = Modifier
                    .padding(innerPadding)
                    .padStartEnd()
                    .fillMaxSize(),
                isRefreshing = false,
                onRefresh = {
                    onRefreshClick()
                    scope.launch {
                        pullToRefreshState.animateToHidden()
                    }
                },
                state = pullToRefreshState,
            ) {
                // child needs to be scrollable so that pull to refresh works
                when {
                    devices == null -> Loading()
                    devices.isEmpty() -> EmptyDeviceList(
                        onAddDeviceClick = onAddDeviceClick,
                        onQuickAdd = onQuickAdd,
                    )
                    else -> DeviceList(
                        devices = devices,
                        modifier = Modifier.fillMaxSize(),
                        onDeviceClick = onDeviceClick,
                        onUnpair = onUnpair,
                        onAddDeviceClick = onAddDeviceClick,
                    )
                }
            }
        },
    )
}

private fun Modifier.padStartEnd(): Modifier = this.padding(horizontal = 16.dp, vertical = 8.dp)

@Composable
private fun EmptyDeviceList(onAddDeviceClick: () -> Unit, onQuickAdd: (String, String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(150.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                Color.Transparent,
                            ),
                        ),
                        shape = CircleShape,
                    ),
            )
            Image(
                painter = painterResource(R.drawable.openscore_logo_foreground),
                contentDescription = null,
                modifier = Modifier.size(104.dp),
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.no_devices_yet),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.pair_devices_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        DetectedSoundcoreDevices(onQuickAdd = onQuickAdd)
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onAddDeviceClick,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Text(
                text = stringResource(R.string.add_device),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun DeviceList(
    devices: List<PairedDevice>,
    modifier: Modifier = Modifier,
    onDeviceClick: (device: PairedDevice) -> Unit = {},
    onUnpair: (device: PairedDevice) -> Unit = {},
    onAddDeviceClick: () -> Unit = {},
) {
    var deviceToUnpair: PairedDevice? by remember { mutableStateOf(null) }
    var offlineDevice: PairedDevice? by remember { mutableStateOf(null) }
    val connectedAddresses = rememberConnectedAddresses()

    fun isOnline(device: PairedDevice): Boolean =
        device.isDemo || connectedAddresses.any { it.equals(device.macAddress, ignoreCase = true) }

    offlineDevice?.let { device ->
        AlertDialog(
            onDismissRequest = { offlineDevice = null },
            title = { Text(stringResource(R.string.device_offline_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.device_offline_message,
                        translateDeviceModel(device.model),
                    ),
                )
            },
            dismissButton = {
                TextButton(onClick = { offlineDevice = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        offlineDevice = null
                        onDeviceClick(device)
                    },
                ) {
                    Text(stringResource(R.string.try_anyway))
                }
            },
        )
    }

    deviceToUnpair?.let { device ->
        AlertDialog(
            onDismissRequest = { deviceToUnpair = null },
            title = { Text(stringResource(id = R.string.unpair_device)) },
            text = {
                Text(
                    stringResource(
                        id = R.string.unpairing_from_device_name,
                        translateDeviceModel(device.model),
                    ),
                )
            },
            dismissButton = {
                TextButton(onClick = { deviceToUnpair = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUnpair(device)
                        deviceToUnpair = null
                    },
                ) {
                    Text(stringResource(R.string.unpair))
                }
            },
        )
    }

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = true,
    ) {
        item {
            Column(Modifier.padding(top = 16.dp, bottom = 8.dp)) {
                Text(
                    text = stringResource(R.string.your_devices),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.your_devices_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(devices) { device ->
            val online = isOnline(device)
            PairedDeviceCard(
                device = device,
                isOnline = online,
                onClick = {
                    if (online) onDeviceClick(device) else offlineDevice = device
                },
                onLongClick = { deviceToUnpair = device },
            )
        }
        item {
            SoundcoreCard(onClick = onAddDeviceClick) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.add_24px),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Text(
                        text = stringResource(R.string.add_device),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    ChevronRight()
                }
            }
        }
        item {
            Text(
                text = stringResource(R.string.long_press_to_unpair),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PairedDeviceCard(
    device: PairedDevice,
    isOnline: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    SoundcoreCard(
        modifier = Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.earbuds_2_24px),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = translateDeviceModel(device.model),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = device.macAddress,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (device.isDemo) {
                Text(
                    text = stringResource(R.string.demo),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 12.dp),
                )
            }
            OnlinePill(isOnline)
            Spacer(Modifier.width(10.dp))
            ChevronRight()
        }
    }
}

@Composable
private fun OnlinePill(isOnline: Boolean) {
    val color = if (isOnline) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = stringResource(if (isOnline) R.string.device_online else R.string.device_offline),
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}

/**
 * Polls Android's audio stack for currently connected Bluetooth audio outputs
 * (A2DP/headset), so the device list can show Online/Offline instead of hanging
 * on a connect attempt.
 */
@Composable
private fun rememberConnectedAddresses(pollMillis: Long = 2000): Set<String> {
    val context = LocalContext.current
    var connected by remember { mutableStateOf(emptySet<String>()) }
    LaunchedEffect(Unit) {
        while (true) {
            connected = try {
                connectedBluetoothAudioAddresses(context)
            } catch (_: Exception) {
                emptySet()
            }
            delay(pollMillis)
        }
    }
    return connected
}

private fun connectedBluetoothAudioAddresses(context: Context): Set<String> {
    val audioManager = context.getSystemService(AudioManager::class.java) ?: return emptySet()
    val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        .filter {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
        }
    if (outputs.isEmpty()) return emptySet()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        return outputs.map { it.address }.toSet()
    }
    // Older devices cannot report the address of an audio device; best effort:
    // if any Bluetooth audio output exists, treat all bonded devices as online.
    val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter ?: return emptySet()
    return try {
        adapter.bondedDevices.map { it.address }.toSet()
    } catch (_: SecurityException) {
        emptySet()
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewDeviceList() {
    OpenSCQ30Theme {
        val devices = ArrayList<PairedDevice>()
        for (i in 1..3) {
            devices.add(PairedDevice("Device #$i", "00:00:$i", isDemo = i % 2 == 0))
        }
        DeviceList(devices)
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewEmptyListingScreen() {
    OpenSCQ30Theme {
        DeviceListingScreen(listOf())
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewDeviceListingScreen() {
    OpenSCQ30Theme {
        val devices = ArrayList<PairedDevice>()
        for (i in 1..10) {
            devices.add(PairedDevice("Device #$i", "00:00:$i", i % 2 == 0))
        }
        DeviceListingScreen(devices)
    }
}
