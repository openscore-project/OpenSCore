package com.openscoreproject.openscore.ui.soundcore

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.openscoreproject.openscore.R
import com.openscoreproject.openscore.lib.wrapper.Select
import com.openscoreproject.openscore.lib.wrapper.Setting
import com.openscoreproject.openscore.lib.wrapper.Value
import com.openscoreproject.openscore.lib.wrapper.toValue

@Composable
fun SoundcoreHomeScreen(
    deviceName: String,
    settings: List<Pair<String, Setting>>,
    onOpenEqualizer: () -> Unit,
    onOpenControls: () -> Unit,
    onOpenSettings: () -> Unit,
    onSetSetting: (String, Value) -> Unit,
    modifier: Modifier = Modifier,
) {
    val leftBattery = settings.setting("batteryLevelLeft") as? Setting.InformationSetting
    val rightBattery = settings.setting("batteryLevelRight") as? Setting.InformationSetting
    val singleBattery = settings.setting("batteryLevel") as? Setting.InformationSetting
    val chargingLeft = settings.informationBool("isChargingLeft")
    val chargingRight = settings.informationBool("isChargingRight")

    val equalizer = rememberLastNonNull(
        settings.setting("presetEqualizerProfile") ?: settings.setting("customEqualizerProfile"),
    )
    val gamingMode = rememberLastNonNull(settings.setting("gamingMode") as? Setting.ToggleSetting)
    val touchTone = rememberLastNonNull(settings.setting("touchTone") as? Setting.ToggleSetting)
    val dualConnections = rememberLastNonNull(settings.setting("dualConnections") as? Setting.ToggleSetting)
    val findDevice = settings.setting("findDevice")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            DeviceHero(
                deviceName = deviceName
                    .replaceFirst(Regex("^soundcore\\s+", RegexOption.IGNORE_CASE), "")
                    .trim(),
                singleBattery = singleBattery,
                leftBattery = leftBattery,
                rightBattery = rightBattery,
                chargingLeft = chargingLeft,
                chargingRight = chargingRight,
            )
        }
        item {
            SoundcoreNavCard(
                icon = R.drawable.equalizer_24px,
                title = stringResource(R.string.equalizer),
                subtitle = equalizer?.localizedValue(),
                onClick = onOpenEqualizer,
            )
        }
        item {
            SoundcoreNavCard(
                icon = R.drawable.earbuds_2_24px,
                title = stringResource(R.string.controls),
                subtitle = stringResource(R.string.controls_summary),
                onClick = onOpenControls,
            )
        }
        if (findDevice is Setting.Action) {
            item {
                SoundcoreNavCard(
                    icon = R.drawable.earbud_case_24px,
                    title = stringResource(R.string.find_device),
                    onClick = { onSetSetting("findDevice", true.toValue()) },
                )
            }
        }
        if (gamingMode != null) {
            item {
                SoundcoreToggleCard(
                    icon = R.drawable.speaker_24px,
                    title = stringResource(R.string.gaming_mode),
                    checked = gamingMode.value,
                    onCheckedChange = { onSetSetting("gamingMode", it.toValue()) },
                )
            }
        }
        if (touchTone != null) {
            item {
                SoundcoreToggleCard(
                    icon = R.drawable.radio_button_checked_24px,
                    title = stringResource(R.string.touch_tone),
                    checked = touchTone.value,
                    onCheckedChange = { onSetSetting("touchTone", it.toValue()) },
                )
            }
        }
        if (dualConnections != null) {
            item {
                SoundcoreToggleCard(
                    icon = R.drawable.devices_other_24px,
                    title = stringResource(R.string.dual_connections),
                    checked = dualConnections.value,
                    onCheckedChange = { onSetSetting("dualConnections", it.toValue()) },
                )
            }
        }
        item {
            SoundcoreNavCard(
                icon = R.drawable.settings_24px,
                title = stringResource(R.string.settings),
                onClick = onOpenSettings,
            )
        }
    }
}

@Composable
private fun DeviceHero(
    deviceName: String,
    singleBattery: Setting.InformationSetting?,
    leftBattery: Setting.InformationSetting?,
    rightBattery: Setting.InformationSetting?,
    chargingLeft: Boolean,
    chargingRight: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(210.dp)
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
            EarbudsArt(Modifier.size(160.dp))
        }
        Text(
            text = deviceName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            if (singleBattery != null) {
                BatteryIndicator(
                    label = "",
                    percentText = singleBattery.translatedValue,
                    isCharging = chargingLeft || chargingRight,
                )
            } else if (leftBattery != null || rightBattery != null) {
                BatteryIndicator(
                    label = "L",
                    percentText = leftBattery?.translatedValue,
                    isCharging = chargingLeft,
                )
                BatteryIndicator(
                    label = "R",
                    percentText = rightBattery?.translatedValue,
                    isCharging = chargingRight,
                )
            }
        }
    }
}

private fun List<Pair<String, Setting>>.setting(id: String): Setting? =
    firstOrNull { it.first == id }?.second

/**
 * Keeps the last non-null value while the device temporarily stops reporting a setting
 * (for example when a single earbud is placed in the case), avoiding cards that
 * disappear and reappear.
 */
@Composable
private fun <T : Any> rememberLastNonNull(value: T?): T? {
    var last by remember { mutableStateOf<T?>(null) }
    if (value != null) {
        SideEffect { last = value }
    }
    return value ?: last
}

private fun List<Pair<String, Setting>>.informationBool(id: String): Boolean =
    (setting(id) as? Setting.InformationSetting)?.value == "true"

private fun Setting.localizedValue(): String? = when (this) {
    is Setting.SelectSetting -> setting.localized(value)
    is Setting.OptionalSelectSetting -> setting.localized(value)
    is Setting.PresetEqualizerProfileSelect -> select.localized(value)
    is Setting.ModifiableSelectSetting -> setting.localized(value)
    is Setting.MultiSelectSetting -> {
        val names = values.mapNotNull { setting.localized(it) }
        if (names.isEmpty()) null else names.joinToString(", ")
    }

    is Setting.InformationSetting -> translatedValue
    else -> null
}

private fun Select.localized(value: String?): String? {
    if (value == null) return null
    val index = options.indexOf(value)
    return localizedOptions.getOrNull(index) ?: value
}
