package com.openscoreproject.openscore.ui.deviceselection.components

import android.bluetooth.BluetoothManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.openscoreproject.openscore.R
import com.openscoreproject.openscore.lib.bindings.translateDeviceModel
import com.openscoreproject.openscore.ui.soundcore.ChevronRight
import com.openscoreproject.openscore.ui.soundcore.SoundcoreCard

private data class DetectedDevice(val name: String, val address: String, val model: String)

/**
 * Lists Soundcore devices that are already paired in Android's Bluetooth settings and have a
 * recognized model, so the user can jump straight into the pairing flow with the model pre-filled.
 */
@Composable
fun DetectedSoundcoreDevices(onQuickAdd: (macAddress: String, model: String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val detected = remember {
        try {
            context.getSystemService(BluetoothManager::class.java)
                ?.adapter
                ?.bondedDevices
                ?.mapNotNull { device ->
                    val name = device.name ?: return@mapNotNull null
                    val model = detectSoundcoreModel(name) ?: return@mapNotNull null
                    DetectedDevice(name, device.address, model)
                }
                ?.distinctBy { it.model }
                ?: emptyList()
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    if (detected.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.onboarding_paired_devices),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        detected.forEach { device ->
            SoundcoreCard(onClick = { onQuickAdd(device.address, device.model) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.earbuds_2_24px),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = device.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = stringResource(
                                R.string.detected_as,
                                translateDeviceModel(device.model),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ChevronRight()
                }
            }
        }
    }
}

/**
 * Best-effort mapping from a Bluetooth advertised name to a Soundcore device model.
 * The user still confirms the device on the next screen, so an unmatched name is harmless.
 */
fun detectSoundcoreModel(name: String): String? {
    val normalized = name.lowercase()
    if (!normalized.contains("soundcore") && !normalized.contains("anker")) return null
    return when {
        normalized.contains("r50i nc") || normalized.contains("p30i") -> "SoundcoreA3959"
        normalized.contains("r50i") ||
            normalized.contains("p20i") ||
            normalized.contains("p25i") -> "SoundcoreA3949"

        normalized.contains("space one pro") -> "SoundcoreA3062"
        normalized.contains("space one") -> "SoundcoreA3035"
        normalized.contains("space a40") -> "SoundcoreA3936"
        normalized.contains("space q45") -> "SoundcoreA3040"
        normalized.contains("liberty 4 nc") -> "SoundcoreA3947"
        normalized.contains("liberty 4 pro") -> "SoundcoreA3954"
        normalized.contains("liberty 4") -> "SoundcoreA3953"
        normalized.contains("liberty 3 pro") -> "SoundcoreA3952"
        normalized.contains("life q30") -> "SoundcoreA3028"
        normalized.contains("life q35") -> "SoundcoreA3027"
        else -> null
    }
}
