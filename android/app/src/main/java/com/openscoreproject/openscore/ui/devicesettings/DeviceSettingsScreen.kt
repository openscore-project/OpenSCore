package com.openscoreproject.openscore.ui.devicesettings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.openscoreproject.openscore.R
import com.openscoreproject.openscore.features.equalizer.storage.LegacyEqualizerProfile
import com.openscoreproject.openscore.features.soundcoredevice.service.ConnectionStatus
import com.openscoreproject.openscore.lib.bindings.OpenScq30Device
import com.openscoreproject.openscore.lib.bindings.translateCategoryId
import com.openscoreproject.openscore.lib.bindings.translateDeviceModel
import com.openscoreproject.openscore.lib.wrapper.QuickPreset
import com.openscoreproject.openscore.lib.wrapper.Setting
import com.openscoreproject.openscore.lib.wrapper.Value
import com.openscoreproject.openscore.ui.devicesettings.screens.CategorySelectionScreen
import com.openscoreproject.openscore.ui.devicesettings.screens.Disconnected
import com.openscoreproject.openscore.ui.devicesettings.screens.EditQuickPresetPage
import com.openscoreproject.openscore.ui.devicesettings.screens.MigrateLegacyEqualizerProfilesScreen
import com.openscoreproject.openscore.ui.devicesettings.screens.QuickPresetsScreen
import com.openscoreproject.openscore.ui.devicesettings.screens.SettingCategoryScreen
import com.openscoreproject.openscore.ui.devicesettings.screens.StatusNotificationScreen
import com.openscoreproject.openscore.ui.soundcore.SoundcoreControlsScreen
import com.openscoreproject.openscore.ui.soundcore.SoundcoreHomeScreen
import com.openscoreproject.openscore.ui.soundcore.ConnectingScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.isActive

@Composable
fun DeviceSettingsScreen(
    onBack: () -> Unit = {},
    connectionStatus: ConnectionStatus,
    setSettingValues: (settingValues: List<Pair<String, Value>>) -> Unit,
    allSettingsFlow: Flow<List<Pair<String, Setting>>>,
    categoryIdsFlow: Flow<List<String>>,
    getSettingsInCategoryFlow: (categoryId: String) -> Flow<List<Pair<String, Setting>>>,
    quickPresetSlotsFlow: Flow<List<String?>>,
    onQuickPresetSlotChange: (Int, String?) -> Unit,
    quickPresetsFlow: Flow<List<QuickPreset>>,
    activateQuickPreset: (name: String) -> Unit,
    createQuickPreset: (name: String) -> Unit,
    deleteQuickPreset: (name: String) -> Unit,
    toggleQuickPresetSetting: (name: String, settingId: String, enabled: Boolean) -> Unit,
    featuredSettingSlotsFlow: Flow<List<String?>>,
    onFeaturedSettingSlotChange: (Int, String?) -> Unit,
    onQuickPresetLoadCurrentSettings: (String) -> Unit,
    legacyEqualizerProfilesFlow: Flow<List<LegacyEqualizerProfile>>,
    onMigrateLegacyEqualizerProfile: (LegacyEqualizerProfile) -> Unit,
) {
    when (connectionStatus) {
        is ConnectionStatus.Connected -> {
            DeviceSettingsNavigationScreen(
                connectionStatus = connectionStatus,
                onBack = onBack,
                setSettingValues = setSettingValues,
                allSettingsFlow = allSettingsFlow,
                categoryIdsFlow = categoryIdsFlow,
                getSettingsInCategoryFlow = getSettingsInCategoryFlow,
                quickPresetSlotsFlow = quickPresetSlotsFlow,
                onQuickPresetSlotChange = onQuickPresetSlotChange,
                quickPresetsFlow = quickPresetsFlow,
                activateQuickPreset = activateQuickPreset,
                createQuickPreset = createQuickPreset,
                deleteQuickPreset = deleteQuickPreset,
                toggleQuickPresetSetting = toggleQuickPresetSetting,
                featuredSettingSlotsFlow = featuredSettingSlotsFlow,
                onFeaturedSettingSlotChange = onFeaturedSettingSlotChange,
                onQuickPresetLoadCurrentSettings = onQuickPresetLoadCurrentSettings,
                legacyEqualizerProfilesFlow = legacyEqualizerProfilesFlow,
                onMigrateLegacyEqualizerProfile = onMigrateLegacyEqualizerProfile,
            )
        }

        ConnectionStatus.AwaitingConnection -> ConnectingScreen(onBack = onBack)

        is ConnectionStatus.Connecting -> ConnectingScreen(onBack = onBack)

        ConnectionStatus.Disconnected -> Disconnected()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeviceSettingsNavigationScreen(
    connectionStatus: ConnectionStatus.Connected,
    onBack: () -> Unit = {},
    setSettingValues: (settingValues: List<Pair<String, Value>>) -> Unit,
    categoryIdsFlow: Flow<List<String>>,
    allSettingsFlow: Flow<List<Pair<String, Setting>>>,
    getSettingsInCategoryFlow: (categoryId: String) -> Flow<List<Pair<String, Setting>>>,
    quickPresetSlotsFlow: Flow<List<String?>>,
    onQuickPresetSlotChange: (Int, String?) -> Unit,
    quickPresetsFlow: Flow<List<QuickPreset>>,
    activateQuickPreset: (name: String) -> Unit,
    createQuickPreset: (name: String) -> Unit,
    deleteQuickPreset: (name: String) -> Unit,
    toggleQuickPresetSetting: (name: String, settingId: String, enabled: Boolean) -> Unit,
    featuredSettingSlotsFlow: Flow<List<String?>>,
    onFeaturedSettingSlotChange: (Int, String?) -> Unit,
    onQuickPresetLoadCurrentSettings: (String) -> Unit,
    legacyEqualizerProfilesFlow: Flow<List<LegacyEqualizerProfile>>,
    onMigrateLegacyEqualizerProfile: (LegacyEqualizerProfile) -> Unit,
) {
    val categoryIds by categoryIdsFlow.collectAsState(emptyList())

    RefreshDeviceStateWhileResumed(connectionStatus.deviceManager.device)

    val listedScreens: MutableList<ScreenInfo> =
        categoryIds.map { Screen.SettingsCategory(it).screenInfo() }.toMutableList()
    listedScreens.add(Screen.QuickPresets.screenInfo)
    listedScreens.add(Screen.StatusNotification.screenInfo)
    listedScreens.add(Screen.MigrateLegacyEqualizerProfiles.screenInfo)

    val navController = rememberNavController()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    // previousBackStackEntry is null while Home (the start destination) is showing. This
    // avoids depending on the exact route string representation used by Navigation.
    val isHome = navController.previousBackStackEntry == null
    // System back pops internal destinations first and leaves the device at Home,
    // matching the top-bar back arrow behaviour.
    BackHandler {
        if (!navController.popBackStack()) {
            onBack()
        }
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground,
                ),
                title = {
                    if (!isHome) {
                        val backStackEntry = currentBackStackEntry
                        if (backStackEntry != null) {
                            val destination = backStackEntry.destination
                            val routeName = when {
                                destination.hasRoute<Screen.QuickPresets>() ->
                                    stringResource(R.string.quick_presets)
                                destination.hasRoute<Screen.StatusNotification>() ->
                                    stringResource(R.string.status_notification)
                                destination.hasRoute<Screen.MigrateLegacyEqualizerProfiles>() ->
                                    stringResource(R.string.migrate_legacy_equalizer_profiles)
                                else -> null
                            }
                            val settingsCategoryId = try {
                                backStackEntry.toRoute<Screen.SettingsCategory>().categoryId
                            } catch (_: Exception) {
                                null
                            }
                            val settingsCategory = settingsCategoryId?.let {
                                if (it == "buttonConfiguration") {
                                    stringResource(R.string.controls)
                                } else {
                                    translateCategoryId(it)
                                }
                            }
                            val editQuickPreset = try {
                                backStackEntry.toRoute<Screen.EditQuickPreset>().name
                            } catch (_: Exception) {
                                null
                            }
                            val modelName = translateDeviceModel(connectionStatus.deviceManager.device.model())

                            Text(routeName ?: settingsCategory ?: editQuickPreset ?: modelName)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            val isAtTopOfStack = !navController.popBackStack()
                            if (isAtTopOfStack) {
                                onBack()
                            }
                        },
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_back_24px),
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    if (isHome) {
                        IconButton(onClick = onBack) {
                            Icon(
                                painter = painterResource(R.drawable.headphones_24px),
                                contentDescription = stringResource(R.string.disconnect),
                            )
                        }
                        IconButton(
                            onClick = {
                                navController.navigate(Screen.ScreenSelection) {
                                    launchSingleTop = true
                                }
                            },
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.settings_24px),
                                contentDescription = stringResource(R.string.settings),
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home,
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 8.dp),
            enterTransition = {
                slideInHorizontally { width -> width / 2 } + fadeIn()
            },
            exitTransition = {
                slideOutHorizontally { width -> -width / 2 } + fadeOut()
            },
            popEnterTransition = {
                slideInHorizontally { width -> -width / 2 } + fadeIn()
            },
            popExitTransition = {
                slideOutHorizontally { width -> width / 2 } + fadeOut()
            },
        ) {
            composable<Screen.Home> {
                val settings by allSettingsFlow.collectAsState(emptyList())
                SoundcoreHomeScreen(
                    deviceName = connectionStatus.deviceManager.deviceName
                        ?: translateDeviceModel(connectionStatus.deviceManager.device.model()),
                    settings = settings,
                    onOpenEqualizer = {
                        navController.navigate(Screen.SettingsCategory("equalizer")) {
                            launchSingleTop = true
                        }
                    },
                    onOpenControls = {
                        navController.navigate(Screen.SettingsCategory("buttonConfiguration")) {
                            launchSingleTop = true
                        }
                    },
                    onOpenSettings = {
                        navController.navigate(Screen.ScreenSelection) {
                            launchSingleTop = true
                        }
                    },
                    onSetSetting = { settingId, value ->
                        setSettingValues(listOf(settingId to value))
                    },
                )
            }
            composable<Screen.ScreenSelection> {
                CategorySelectionScreen(
                    screens = listedScreens,
                    onNavigation = { screen ->
                        navController.navigate(screen) {
                            popUpTo(Screen.ScreenSelection)
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable<Screen.SettingsCategory> { backStackEntry ->
                val route = backStackEntry.toRoute<Screen.SettingsCategory>()
                val settings by getSettingsInCategoryFlow(route.categoryId).collectAsState(emptyList())
                if (route.categoryId == "buttonConfiguration") {
                    SoundcoreControlsScreen(
                        settings = settings,
                        setSettings = setSettingValues,
                    )
                } else {
                    SettingCategoryScreen(
                        deviceModel = connectionStatus.deviceManager.device.model(),
                        categoryId = route.categoryId,
                        settings = settings,
                        setSettings = setSettingValues,
                    )
                }
            }

            composable<Screen.QuickPresets> {
                val quickPresets by quickPresetsFlow.collectAsState(emptyList())
                QuickPresetsScreen(
                    quickPresets = quickPresets,
                    onActivate = activateQuickPreset,
                    onCreate = createQuickPreset,
                    onEdit = { navController.navigate(Screen.EditQuickPreset(it)) },
                    onDelete = deleteQuickPreset,
                )
            }

            composable<Screen.EditQuickPreset> { backStackEntry ->
                val route = backStackEntry.toRoute<Screen.EditQuickPreset>()
                val quickPresets by quickPresetsFlow.collectAsState(emptyList())
                val quickPreset = quickPresets.find { it.name == route.name }
                val settings by allSettingsFlow.collectAsState(emptyList())
                if (quickPreset != null) {
                    EditQuickPresetPage(
                        settings = settings.toMap(),
                        quickPreset = quickPreset,
                        onToggleSetting = toggleQuickPresetSetting,
                        onLoadCurrentSettings = { onQuickPresetLoadCurrentSettings(quickPreset.name) },
                    )
                }
            }

            composable<Screen.StatusNotification> {
                val settings by allSettingsFlow.collectAsState(emptyList())
                val featuredSettingSlots by featuredSettingSlotsFlow.collectAsState(emptyList())
                val quickPresets by quickPresetsFlow.collectAsState(emptyList())
                val quickPresetSlots by quickPresetSlotsFlow.collectAsState(emptyList())
                StatusNotificationScreen(
                    settingIds = settings.map { it.first },
                    featuredSettingSlots = featuredSettingSlots,
                    onFeaturedSettingSlotChange = onFeaturedSettingSlotChange,
                    quickPresets = quickPresets.map { it.name },
                    quickPresetSlots = quickPresetSlots,
                    onQuickPresetSlotChange = onQuickPresetSlotChange,
                )
            }

            composable<Screen.MigrateLegacyEqualizerProfiles> {
                val legacyEqualizerProfiles by legacyEqualizerProfilesFlow.collectAsState(emptyList())
                MigrateLegacyEqualizerProfilesScreen(
                    legacyEqualizerProfiles = legacyEqualizerProfiles,
                    onMigrateLegacyEqualizerProfile = onMigrateLegacyEqualizerProfile,
                )
            }
        }
    }
}

/**
 * Polls the device for a fresh state while the UI is in the foreground (RESUMED). The earbuds
 * do not always push a state update when a single bud is inserted into the case, so this keeps
 * per-bud battery/TWS status accurate. It stops as soon as the app is backgrounded.
 */
@Composable
private fun RefreshDeviceStateWhileResumed(device: OpenScq30Device, pollMillis: Long = 2000) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, device) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (isActive) {
                delay(pollMillis)
                try {
                    device.refreshState()
                } catch (ex: Exception) {
                    android.util.Log.w("DeviceSettingsScreen", "failed to refresh state", ex)
                }
            }
        }
    }
}
