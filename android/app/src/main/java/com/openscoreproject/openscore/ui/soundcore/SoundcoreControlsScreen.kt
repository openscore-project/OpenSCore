package com.openscoreproject.openscore.ui.soundcore

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.openscoreproject.openscore.R
import com.openscoreproject.openscore.lib.wrapper.Select
import com.openscoreproject.openscore.lib.wrapper.Setting
import com.openscoreproject.openscore.lib.wrapper.Value
import com.openscoreproject.openscore.lib.wrapper.toValue

private data class PressKind(val suffix: String, @StringRes val label: Int)

private val pressKinds = listOf(
    PressKind("SinglePress", R.string.single_tap),
    PressKind("DoublePress", R.string.double_tap),
    PressKind("TriplePress", R.string.triple_tap),
    PressKind("LongPress", R.string.tap_and_hold),
)

private data class Selectable(val select: Select, val value: String?)

private data class EditingSetting(
    val id: String,
    val title: String,
    val select: Select,
    val value: String?,
)

@Composable
fun SoundcoreControlsScreen(
    settings: List<Pair<String, Setting>>,
    setSettings: (List<Pair<String, Value>>) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSide by rememberSaveable { mutableIntStateOf(1) }
    var editing by remember { mutableStateOf<EditingSetting?>(null) }
    val sidePrefix = if (selectedSide == 0) "left" else "right"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        EarbudsArt(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .padding(top = 8.dp),
            leftActive = selectedSide == 0,
            rightActive = selectedSide == 1,
        )
        SoundcoreSegmentedControl(
            options = listOf(stringResource(R.string.left), stringResource(R.string.right)),
            selectedIndex = selectedSide,
            onSelected = { selectedSide = it },
        )
        pressKinds.forEach { kind ->
            val id = sidePrefix + kind.suffix
            val setting = settings.firstOrNull { it.first == id }?.second ?: return@forEach
            val selectable = setting.asSelectable() ?: return@forEach
            val label = stringResource(kind.label)
            SoundcoreCard(
                onClick = {
                    editing = EditingSetting(
                        id = id,
                        title = label,
                        select = selectable.select,
                        value = selectable.value,
                    )
                },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = selectable.select.localized(selectable.value)
                                ?: stringResource(R.string.none),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    ChevronRight()
                }
            }
        }
        val reset = settings.firstOrNull { it.first == "resetButtonsToDefault" }?.second
        if (reset is Setting.Action) {
            TextButton(
                onClick = { setSettings(listOf("resetButtonsToDefault" to true.toValue())) },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(
                    text = stringResource(R.string.reset),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    editing?.let { current ->
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(current.title) },
            text = {
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    items(current.select.options.indices.toList()) { index ->
                        val option = current.select.options[index]
                        val localized = current.select.localizedOptions.getOrNull(index) ?: option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    setSettings(listOf(current.id to option.toValue()))
                                    editing = null
                                }
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = localized,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            if (option == current.value) {
                                Icon(
                                    painter = painterResource(R.drawable.check_24px),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {},
        )
    }
}

private fun Setting.asSelectable(): Selectable? = when (this) {
    is Setting.SelectSetting -> Selectable(setting, value)
    is Setting.OptionalSelectSetting -> Selectable(setting, value)
    is Setting.ModifiableSelectSetting -> Selectable(setting, value)
    else -> null
}

private fun Select.localized(value: String?): String? {
    if (value == null) return null
    val index = options.indexOf(value)
    return localizedOptions.getOrNull(index) ?: value
}
