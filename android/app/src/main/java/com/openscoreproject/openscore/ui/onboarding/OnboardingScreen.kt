package com.openscoreproject.openscore.ui.onboarding

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.openscoreproject.openscore.R
import com.openscoreproject.openscore.lib.bindings.translateDeviceModel
import com.openscoreproject.openscore.lib.wrapper.PairedDevice
import com.openscoreproject.openscore.ui.deviceselection.DeviceSelectionViewModel
import com.openscoreproject.openscore.ui.deviceselection.components.detectSoundcoreModel
import com.openscoreproject.openscore.ui.utils.PermissionCheck

private data class PairedSoundcoreDevice(val name: String, val address: String, val model: String?)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DeviceSelectionViewModel = hiltViewModel(),
) {
    val bluetoothPermission = if (Build.VERSION.SDK_INT >= 31) {
        Manifest.permission.BLUETOOTH_CONNECT
    } else {
        Manifest.permission.BLUETOOTH
    }
    val activity = LocalActivity.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(32.dp))
        Box(contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(150.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                Color.Transparent,
                            ),
                        ),
                        shape = CircleShape,
                    ),
            )
            Image(
                painter = painterResource(R.drawable.openscore_logo_foreground),
                contentDescription = null,
                modifier = Modifier.size(110.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.onboarding_tagline),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        PermissionCheck(
            permission = bluetoothPermission,
            prompt = stringResource(R.string.bluetooth_permission_is_required),
        ) {
            PairedDevices { device ->
                val model = device.model
                if (model != null && activity != null) {
                    viewModel.pair(
                        activity = activity,
                        pairedDevice = PairedDevice(
                            macAddress = device.address,
                            model = model,
                            isDemo = false,
                        ),
                        onPaired = onFinished,
                    )
                } else {
                    onFinished()
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onFinished,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Text(
                text = stringResource(R.string.onboarding_get_started),
                modifier = Modifier.padding(vertical = 6.dp),
                fontWeight = FontWeight.SemiBold,
            )
        }
        TextButton(onClick = onFinished) {
            Text(
                text = stringResource(R.string.onboarding_skip),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PairedDevices(onDeviceTap: (PairedSoundcoreDevice) -> Unit) {
    val context = LocalContext.current
    val devices = remember {
        try {
            context.getSystemService(BluetoothManager::class.java)
                ?.adapter
                ?.bondedDevices
                ?.filter { device ->
                    val name = device.name ?: return@filter false
                    name.contains("soundcore", ignoreCase = true) ||
                        name.contains("anker", ignoreCase = true)
                }
                ?.map { device ->
                    val name = device.name ?: "Unknown"
                    PairedSoundcoreDevice(name, device.address, detectSoundcoreModel(name))
                }
                ?: emptyList()
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.onboarding_paired_devices),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (devices.isEmpty()) {
            Text(
                text = stringResource(R.string.onboarding_no_devices),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            devices.forEach { device ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .clickable { onDeviceTap(device) }
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(R.drawable.earbuds_2_24px),
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = device.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = device.model?.let { model ->
                                stringResource(R.string.detected_as, translateDeviceModel(model))
                            } ?: device.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = stringResource(
                            if (device.model != null) R.string.tap_to_setup else R.string.onboarding_paired,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

object OnboardingState {
    private const val PREFERENCES_NAME = "onboarding"
    private const val COMPLETED_KEY = "completed"

    fun isCompleted(context: Context): Boolean =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getBoolean(COMPLETED_KEY, false)

    fun setCompleted(context: Context) {
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(COMPLETED_KEY, true)
            .apply()
    }
}
