package com.zenin.ampy.ui.screen

import androidx.compose.material3.LoadingIndicator
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Alignment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.zenin.ampy.R
import com.zenin.ampy.ui.components.AppScaffold
import com.zenin.ampy.ui.components.DeviceCard
import com.zenin.ampy.ui.components.SectionHeader
import com.zenin.ampy.ui.components.SegmentedGroup
import com.zenin.ampy.ui.components.page
import com.zenin.ampy.vm.BatteryLogViewModel

@Composable
fun UniversalSupportLogcat(batteryLogViewModel: BatteryLogViewModel, onBack: () -> Unit) {
    val deviceInfo by batteryLogViewModel.deviceInfo.collectAsState()
    val logMap by batteryLogViewModel.latestLog.collectAsStateWithLifecycle()
    val capacityMah by batteryLogViewModel.batteryCapacityMah.collectAsStateWithLifecycle()
    val entries = logMap.orEmpty().entries.toList()

    AppScaffold(title = stringResource(R.string.get_from_logcat_title), onBack = onBack) { padding ->
        LazyColumn(contentPadding = padding.page(), modifier = Modifier.fillMaxWidth()) {
            item { DeviceCard(deviceInfo, capacityMah) }
            item { SectionHeader(stringResource(R.string.get_from_logcat)) }
            item {
                if (entries.isEmpty()) {
                    SegmentedGroup(listOf {
                        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            LoadingIndicator()
                            Text(
                                stringResource(R.string.waiting_for_battery_data_from_logcat),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    })
                } else {
                    SegmentedGroup(entries.map { entry ->
                        @Composable {
                            Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                Text(
                                    entry.key,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(0.85f)
                                )
                                Text(
                                    entry.value,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                    modifier = Modifier.weight(1.15f)
                                )
                            }
                        }
                    })
                }
            }
        }
    }
}
