package com.openscoreproject.openscore.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.openscoreproject.openscore.R
import com.openscoreproject.openscore.features.preferences.prefersDarkTheme
import com.openscoreproject.openscore.features.preferences.prefersDynamicColor
import com.openscoreproject.openscore.features.soundcoredevice.service.ConnectionStatus
import com.openscoreproject.openscore.ui.deviceselection.DeviceSelectionScreen
import com.openscoreproject.openscore.ui.devicesettings.DeviceSettingsScreen
import com.openscoreproject.openscore.ui.onboarding.OnboardingScreen
import com.openscoreproject.openscore.ui.onboarding.OnboardingState
import com.openscoreproject.openscore.ui.theme.OpenSCQ30Theme
import com.openscoreproject.openscore.ui.soundcore.ConnectingScreen

@Composable
fun OpenSCQ30Root(viewModel: OpenSCQ30RootViewModel = hiltViewModel()) {
    viewModel.toastHandler.Show()
    val context = LocalContext.current
    var onboardingCompleted by rememberSaveable {
        mutableStateOf(OnboardingState.isCompleted(context))
    }
    OpenSCQ30Theme(
        darkTheme = prefersDarkTheme(),
        dynamicColor = prefersDynamicColor(),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(Modifier.safeDrawingPadding()) {
                if (viewModel.version2BreakingChangesMessage.shouldShow.collectAsState(false).value) {
                    WhatsNew(
                        messageHtml = stringResource(R.string.version_2_breaking_changes),
                        onClose = { viewModel.version2BreakingChangesMessage.setShown() },
                    )
                }

                val connectionStatus by viewModel.connectionStatusFlow.collectAsState()

                val isConnected =
                    connectionStatus is ConnectionStatus.Connected || connectionStatus is ConnectionStatus.Connecting
                BackHandler(enabled = isConnected) {
                    viewModel.stopDeviceService()
                }
                AnimatedContent(
                    targetState = isConnected,
                    transitionSpec = {
                        val widthDivisor = if (targetState) 2 else -2
                        slideInHorizontally { width -> width / widthDivisor } + fadeIn() togetherWith
                            slideOutHorizontally { width -> width / -widthDivisor } + fadeOut() using
                            SizeTransform(
                                clip = false,
                            )
                    },
                    label = "Selection to Settings animation",
                ) { animationIsConnected ->
                    if (animationIsConnected) {
                        val deviceSettings = viewModel.deviceSettingsManager.collectAsState().value
                        AnimatedContent(
                            targetState = deviceSettings != null,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(260)) togetherWith
                                    fadeOut(animationSpec = tween(260))
                            },
                            label = "Connecting to settings fade",
                        ) { settingsReady ->
                            if (settingsReady && deviceSettings != null) {
                            DeviceSettingsScreen(
                                connectionStatus = connectionStatus,
                                onBack = { viewModel.stopDeviceService() },
                                setSettingValues = { deviceSettings.setSettingValues(it) },
                                allSettingsFlow = deviceSettings.allSettingsFlow,
                                categoryIdsFlow = deviceSettings.categoryIdsFlow,
                                getSettingsInCategoryFlow = { deviceSettings.getSettingsInCategoryFlow(it) },
                                quickPresetSlotsFlow = deviceSettings.quickPresetSlots,
                                onQuickPresetSlotChange = { index, name ->
                                    deviceSettings.setQuickPresetSlot(index, name)
                                },
                                quickPresetsFlow = deviceSettings.quickPresetsFlow,
                                activateQuickPreset = { deviceSettings.activateQuickPreset(it) },
                                createQuickPreset = { deviceSettings.createQuickPreset(it) },
                                deleteQuickPreset = { deviceSettings.deleteQuickPreset(it) },
                                toggleQuickPresetSetting = { name: String, settingId: String, enabled: Boolean ->
                                    deviceSettings.toggleQuickPresetSetting(name, settingId, enabled)
                                },
                                featuredSettingSlotsFlow = deviceSettings.featuredSettingSlots,
                                onFeaturedSettingSlotChange = { index, name ->
                                    deviceSettings.setFeaturedSettingSlot(index, name)
                                },
                                onQuickPresetLoadCurrentSettings = { deviceSettings.createQuickPreset(it) },
                                legacyEqualizerProfilesFlow = deviceSettings.legacyEqualizerProfilesFlow,
                                onMigrateLegacyEqualizerProfile = { deviceSettings.migrateLegacyEqualizerProfile(it) },
                            )
                            } else {
                                ConnectingScreen(onBack = { viewModel.stopDeviceService() })
                            }
                        }
                    } else if (onboardingCompleted) {
                        DeviceSelectionScreen(
                            onDeviceSelected = { viewModel.selectDevice(it.macAddress) },
                        )
                    } else {
                        OnboardingScreen(
                            onFinished = {
                                OnboardingState.setCompleted(context)
                                onboardingCompleted = true
                            },
                        )
                    }
                }
            }
        }
    }
}
