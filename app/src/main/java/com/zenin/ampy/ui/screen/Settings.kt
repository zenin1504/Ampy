package com.zenin.ampy.ui.screen

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.zenin.ampy.R
import com.zenin.ampy.ui.components.AppScaffold
import com.zenin.ampy.ui.components.PrefItem
import com.zenin.ampy.ui.components.SectionHeader
import com.zenin.ampy.ui.components.SegmentedGroup
import com.zenin.ampy.ui.components.SwitchPref
import com.zenin.ampy.ui.components.page
import com.zenin.ampy.vm.SettingsViewModel
import kotlin.math.roundToInt

private val REFRESH_TICKS = listOf(200, 500, 800, 1000, 2000, 3000, 5000, 10000)
private const val DEFAULT_REFRESH = 1000

@Composable
fun Settings(
    settingsVM: SettingsViewModel,
    onBack: () -> Unit,
    onOpenLogcat: () -> Unit
) {
    val context = LocalContext.current
    val darkModeEnabled by settingsVM.darkModeEnabled.collectAsState()
    val followSystemTheme by settingsVM.followSystemTheme.collectAsState()
    val dailyHistoryEnabled by settingsVM.dailyHistoryEnabled.collectAsState()
    val refreshInterval by settingsVM.refreshInterval.collectAsState()
    val rootMode by settingsVM.rootMode.collectAsState()
    var showRefreshDialog by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    val versionName = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }

    AppScaffold(title = stringResource(R.string.settings), onBack = onBack) { padding ->
        LazyColumn(contentPadding = padding.page(), modifier = Modifier.fillMaxWidth()) {
            item { SectionHeader(stringResource(R.string.ui)) }
            item {
                SegmentedGroup(
                    listOf(
                        {
                            SwitchPref(
                                title = stringResource(R.string.follow_system_theme),
                                icon = R.drawable.palette_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                checked = followSystemTheme,
                                onCheckedChange = { settingsVM.setFollowSystem(it) }
                            )
                        },
                        {
                            SwitchPref(
                                title = stringResource(R.string.enable_dark_mode),
                                icon = R.drawable.dark_mode_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                checked = darkModeEnabled,
                                enabled = !followSystemTheme,
                                onCheckedChange = { settingsVM.setDarkMode(it) }
                            )
                        }
                    )
                )
            }

            item { SectionHeader(stringResource(R.string.battery_short)) }
            item {
                SegmentedGroup(
                    listOf(
                        {
                            PrefItem(
                                title = stringResource(R.string.set_refresh_interval_ms),
                                summary = stringResource(R.string.current_value, refreshInterval),
                                icon = R.drawable.hourglass_bottom_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                onClick = { showRefreshDialog = true }
                            )
                        },
                        {
                            PrefItem(
                                title = stringResource(R.string.battery_current),
                                summary = stringResource(R.string.current_sign_info),
                                icon = R.drawable.speed_24dp_1f1f1f_fill0_wght400_grad0_opsz24
                            )
                        },
                        {
                            PrefItem(
                                title = stringResource(R.string.get_from_logcat),
                                icon = R.drawable.science_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                onClick = onOpenLogcat
                            )
                        }
                    )
                )
            }

            item { SectionHeader(stringResource(R.string.root_mode)) }
            item {
                SegmentedGroup(listOf {
                    SwitchPref(
                        title = stringResource(R.string.root_mode),
                        summary = stringResource(R.string.root_mode_summary),
                        icon = R.drawable.build_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                        checked = rootMode,
                        onCheckedChange = { on ->
                            settingsVM.setRootMode(on) { granted ->
                                if (!granted) {
                                    Toast.makeText(context, context.getString(R.string.root_denied), Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                })
            }

            item { SectionHeader(stringResource(R.string.history)) }
            item {
                SegmentedGroup(listOf {
                    SwitchPref(
                        title = stringResource(R.string.automatic_daily_charge_cycle_log),
                        icon = R.drawable.library_books_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                        checked = dailyHistoryEnabled,
                        onCheckedChange = { settingsVM.setDailyHistoryEnabled(it, context) }
                    )
                })
            }

            item { SectionHeader(stringResource(R.string.about)) }
            item {
                SegmentedGroup(
                    listOf(
                        {
                            PrefItem(
                                title = stringResource(R.string.app_name),
                                summary = stringResource(R.string.version, versionName),
                                icon = R.drawable.info_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                onClick = { showAbout = true }
                            )
                        },
                        {
                            PrefItem(
                                title = stringResource(R.string.check_for_updates),
                                icon = R.drawable.update_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                onClick = {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, "https://github.com/zenin1504/Ampy/releases".toUri())
                                    )
                                }
                            )
                        }
                    )
                )
            }
        }
    }

    if (showRefreshDialog) {
        RefreshIntervalDialog(
            refreshInterval = refreshInterval,
            onIntervalChange = { settingsVM.setRefreshInterval(it) },
            onDismiss = { showRefreshDialog = false }
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text(stringResource(R.string.version, versionName)) },
            text = {
                Text(
                    stringResource(R.string.instructions_content).trimIndent(),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) { Text(stringResource(R.string.close)) }
            }
        )
    }
}

@Composable
private fun RefreshIntervalDialog(
    refreshInterval: Int,
    onIntervalChange: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var index by remember {
        mutableIntStateOf(REFRESH_TICKS.indexOfFirst { it >= refreshInterval }.let { if (it == -1) REFRESH_TICKS.lastIndex else it })
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.set_refresh_interval_ms)) },
        text = {
            Column {
                Text(
                    stringResource(R.string.current_value, REFRESH_TICKS[index]),
                    style = MaterialTheme.typography.titleMedium
                )
                Slider(
                    value = index.toFloat(),
                    onValueChange = {
                        index = it.roundToInt().coerceIn(0, REFRESH_TICKS.lastIndex)
                        onIntervalChange(REFRESH_TICKS[index])
                    },
                    valueRange = 0f..REFRESH_TICKS.lastIndex.toFloat(),
                    steps = REFRESH_TICKS.size - 2
                )
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.oem_refresh_interval_limitation_description), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.refresh_interval_battery_drain_description), style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
        dismissButton = {
            TextButton(onClick = {
                onIntervalChange(DEFAULT_REFRESH)
                onDismiss()
            }) { Text(stringResource(R.string.reset)) }
        }
    )
}
