package com.zenin.ampy.ui.screen

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import com.zenin.ampy.ui.components.ChipCheck
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.zenin.ampy.R
import com.zenin.ampy.ui.components.AppScaffold
import com.zenin.ampy.ui.components.PrefItem
import com.zenin.ampy.ui.components.SectionHeader
import com.zenin.ampy.ui.components.SegmentedGroup
import com.zenin.ampy.ui.components.SettingsAction
import com.zenin.ampy.ui.components.SwitchPref
import com.zenin.ampy.ui.components.page
import com.zenin.ampy.vm.BatteryMonitorSettingsViewModel

@Composable
fun BatteryMonitor(
    battMonVM: BatteryMonitorSettingsViewModel,
    onOpenFloatingWindowSettings: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val items by battMonVM.availableEntries.collectAsState()
    val visibleSet by battMonVM.visibleEntries.collectAsState()
    // An empty saved set means "show everything".
    val currentSelection = visibleSet.ifEmpty { items.toSet() }
    val exactAlarmLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { battMonVM.onKeepAliveSettingsReturned() }

    AppScaffold(
        title = stringResource(R.string.battery_monitor),
        actions = { SettingsAction(onOpenSettings) }
    ) { padding ->
        LazyColumn(contentPadding = padding.page(), modifier = Modifier.fillMaxWidth()) {
            item { SectionHeader(stringResource(R.string.notification)) }
            item { SegmentedGroup(listOf { BatteryMonitorSwitch(battMonVM) }) }

            item { SectionHeader(stringResource(R.string.floating_window)) }
            item {
                SegmentedGroup(
                    listOf(
                        { FloatingWindowSwitch(battMonVM) },
                        {
                            PrefItem(
                                title = stringResource(R.string.floating_window_settings_list_item_title),
                                icon = R.drawable.mobile_gear_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                                onClick = onOpenFloatingWindowSettings
                            )
                        }
                    )
                )
            }

            item { SectionHeader(stringResource(R.string.battery_monitor_entry_settings)) }
            item {
                SegmentedGroup(listOf {
                    PrefItem(
                        title = stringResource(R.string.please_select_the_entries_you_want_to_show_in_the_battery_monitor),
                        below = {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                items.forEach { entry ->
                                    val checked = entry in currentSelection
                                    FilterChip(
                                        selected = checked,
                                        onClick = {
                                            battMonVM.setVisibleEntries(
                                                if (checked) currentSelection - entry else currentSelection + entry
                                            )
                                        },
                                        label = { Text(stringResource(entry.titleRes)) },
                                        leadingIcon = { ChipCheck(checked) }
                                    )
                                }
                            }
                        }
                    )
                })
            }

            item { SectionHeader(stringResource(R.string.keep_monitor_alive)) }
            item {
                SegmentedGroup(listOf {
                    PrefItem(
                        title = stringResource(R.string.open_exact_alarm_settings),
                        summary = stringResource(R.string.exact_alarm_info),
                        icon = R.drawable.update_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                        enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                        onClick = { openExactAlarmSettings(context, exactAlarmLauncher) }
                    )
                })
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp)
                ) {
                    Row(Modifier.padding(16.dp)) {
                        Icon(painterResource(R.drawable.info_24dp_1f1f1f_fill0_wght400_grad0_opsz24), contentDescription = null)
                        Spacer(Modifier.width(12.dp))
                        Text(stringResource(R.string.disable_battery_optimization), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

private fun openExactAlarmSettings(context: Context, launcher: ActivityResultLauncher<Intent>) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
        data = "package:${context.packageName}".toUri()
    }
    try {
        launcher.launch(intent)
    } catch (e: Exception) {
        // Some ROMs do not implement this settings screen.
    }
}

@Composable
fun FloatingWindowSwitch(battMonVM: BatteryMonitorSettingsViewModel) {
    val context = LocalContext.current
    val isFloatingWindowOn by battMonVM.isFloatingWindowOn.collectAsState()

    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        if (Settings.canDrawOverlays(context)) {
            battMonVM.startFloatingWindow()
        } else {
            Toast.makeText(context, context.getString(R.string.overlay_permission_denied), Toast.LENGTH_SHORT).show()
        }
    }

    SwitchPref(
        title = stringResource(R.string.show_in_floating_window),
        icon = R.drawable.pip_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
        checked = isFloatingWindowOn,
        onCheckedChange = { on ->
            when {
                !on -> battMonVM.stopFloatingWindow()
                Settings.canDrawOverlays(context) -> battMonVM.startFloatingWindow()
                else -> overlayPermissionLauncher.launch(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:${context.packageName}".toUri())
                )
            }
        }
    )
}

private fun startMonitorWithKeepAlive(
    context: Context,
    battMonVM: BatteryMonitorSettingsViewModel,
    launcher: ActivityResultLauncher<Intent>
) {
    battMonVM.startMonitor()
    // Exact alarms keep the watchdog working through Doze and allow the
    // system to restart the foreground service after an OEM kill.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !battMonVM.canScheduleExactAlarms()) {
        openExactAlarmSettings(context, launcher)
    }
}

@Composable
fun BatteryMonitorSwitch(battMonVM: BatteryMonitorSettingsViewModel) {
    val context = LocalContext.current
    val isMonitoring by battMonVM.isMonitoring.collectAsState()

    val keepAliveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        battMonVM.onKeepAliveSettingsReturned()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) {
            startMonitorWithKeepAlive(context, battMonVM, keepAliveLauncher)
        } else {
            Toast.makeText(context, context.getString(R.string.notification_permission_denied), Toast.LENGTH_SHORT).show()
            battMonVM.stopMonitor()
        }
    }

    SwitchPref(
        title = stringResource(R.string.show_in_notification_bar),
        icon = R.drawable.notifications_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
        checked = isMonitoring,
        onCheckedChange = { on ->
            when {
                !on -> battMonVM.stopMonitor()
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED ->
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                else -> startMonitorWithKeepAlive(context, battMonVM, keepAliveLauncher)
            }
        }
    )
}
