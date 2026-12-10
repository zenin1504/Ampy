package com.zenin.ampy.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilterChip
import com.zenin.ampy.ui.components.ChipCheck
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zenin.ampy.R
import com.zenin.ampy.ui.components.AppScaffold
import com.zenin.ampy.ui.components.PrefItem
import com.zenin.ampy.ui.components.SectionHeader
import com.zenin.ampy.ui.components.SegmentedGroup
import com.zenin.ampy.ui.components.SliderPref
import com.zenin.ampy.ui.components.SwitchPref
import com.zenin.ampy.ui.components.page
import com.zenin.ampy.vm.FloatingWindowSettingsViewModel

@Composable
fun FloatingWindowSettings(vm: FloatingWindowSettingsViewModel, onBack: () -> Unit) {
    val alpha by vm.floatingWindowAlpha.collectAsState()
    val size by vm.floatingWindowSize.collectAsState()
    val touchable by vm.floatingWindowTouchable.collectAsState()
    val textColorKey by vm.floatingWindowTextColor.collectAsState()
    val backgroundColorKey by vm.floatingWindowBackgroundColor.collectAsState()
    val fontWeight by vm.floatingWindowFontWeight.collectAsState()
    val textStrokeEnabled by vm.floatingWindowTextStrokeEnabled.collectAsState()
    val textShadowEnabled by vm.floatingWindowTextShadowEnabled.collectAsState()

    val textColorOptions = listOf(
        "auto" to stringResource(R.string.color_auto),
        "primary" to stringResource(R.string.color_primary),
        "secondary" to stringResource(R.string.color_secondary),
        "error" to stringResource(R.string.color_error)
    )
    val backgroundColorOptions = listOf(
        "auto" to stringResource(R.string.color_auto),
        "primaryContainer" to stringResource(R.string.color_primary_container),
        "secondaryContainer" to stringResource(R.string.color_secondary_container),
        "errorContainer" to stringResource(R.string.color_error_container)
    )

    AppScaffold(title = stringResource(R.string.floating_window_settings), onBack = onBack) { padding ->
        LazyColumn(contentPadding = padding.page(), modifier = Modifier.fillMaxWidth()) {
            item { SectionHeader(stringResource(R.string.general)) }
            item {
                SegmentedGroup(
                    listOf(
                        {
                            SliderPref(
                                title = stringResource(R.string.opacity, String.format("%.2f", alpha)),
                                icon = R.drawable.opacity_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                value = alpha,
                                onValueChange = vm::setFloatingWindowAlpha,
                                valueRange = 0f..1f
                            )
                        },
                        {
                            SliderPref(
                                title = stringResource(R.string.size, String.format("%.2f", size)),
                                icon = R.drawable.resize_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                value = size,
                                onValueChange = vm::setFloatingWindowSize,
                                valueRange = 0.5f..2f
                            )
                        },
                        {
                            ChoicePref(
                                title = stringResource(R.string.background_color),
                                icon = R.drawable.format_color_fill_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                options = backgroundColorOptions,
                                selected = backgroundColorKey,
                                onSelect = vm::setFloatingWindowBackgroundColor
                            )
                        }
                    )
                )
            }

            item { SectionHeader(stringResource(R.string.text)) }
            item {
                SegmentedGroup(
                    listOf(
                        {
                            ChoicePref(
                                title = stringResource(R.string.text_color),
                                icon = R.drawable.format_color_text_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                options = textColorOptions,
                                selected = textColorKey,
                                onSelect = vm::setFloatingWindowTextColor
                            )
                        },
                        {
                            SliderPref(
                                title = stringResource(R.string.font_weight, fontWeight),
                                icon = R.drawable.format_bold_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                value = fontWeight.toFloat(),
                                onValueChange = { vm.setFloatingWindowFontWeight(it.toInt()) },
                                valueRange = 100f..900f,
                                steps = 7
                            )
                        },
                        {
                            SwitchPref(
                                title = stringResource(R.string.text_stroke),
                                icon = R.drawable.border_all_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                checked = textStrokeEnabled,
                                onCheckedChange = vm::setFloatingWindowTextStrokeEnabled
                            )
                        },
                        {
                            SwitchPref(
                                title = stringResource(R.string.text_shadow),
                                icon = R.drawable.shadow_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                checked = textShadowEnabled,
                                onCheckedChange = vm::setFloatingWindowTextShadowEnabled
                            )
                        }
                    )
                )
            }

            item { SectionHeader(stringResource(R.string.interaction)) }
            item {
                SegmentedGroup(listOf {
                    SwitchPref(
                        title = stringResource(R.string.enable_touch),
                        icon = R.drawable.touch_app_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                        checked = touchable,
                        onCheckedChange = vm::setFloatingWindowTouchable
                    )
                })
            }

            item {
                OutlinedButton(
                    onClick = vm::resetFloatingWindowSettings,
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp)
                ) { Text(stringResource(R.string.reset)) }
            }
        }
    }
}

@Composable
private fun ChoicePref(
    title: String,
    icon: Int,
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit
) {
    PrefItem(title = title, icon = icon, below = {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
            options.forEach { (key, name) ->
                FilterChip(
                    selected = key == selected,
                    onClick = { onSelect(key) },
                    label = { Text(name) },
                    leadingIcon = { ChipCheck(key == selected) }
                )
            }
        }
    })
}
