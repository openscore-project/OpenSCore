package com.openscoreproject.openscore.ui.devicesettings.screens.categoryoverrides

import androidx.compose.runtime.Composable
import com.openscoreproject.openscore.lib.wrapper.Setting
import com.openscoreproject.openscore.lib.wrapper.Value

val categoryScreenOverrides: Map<String, List<CategoryOverride>> = mapOf(
    "equalizer" to listOf(SoundcoreEqualizerScreen),
)

interface CategoryOverride {
    fun shouldOverride(deviceModel: String, settings: List<Pair<String, Setting>>): Boolean

    @Composable
    fun Screen(settings: List<Pair<String, Setting>>, setSettings: (List<Pair<String, Value>>) -> Unit)
}
