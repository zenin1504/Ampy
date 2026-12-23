package com.zenin.ampy.ui.screen

import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.foundation.layout.Arrangement
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.zenin.ampy.R
import com.zenin.ampy.data.model.BatteryInfo
import com.zenin.ampy.data.model.BatteryInfoType
import com.zenin.ampy.nativelib.AmpyStatsNative
import com.zenin.ampy.nativelib.PowerStats
import com.zenin.ampy.ui.components.AppScaffold
import com.zenin.ampy.ui.components.BatteryHero
import com.zenin.ampy.ui.components.CardWithPowerChart
import com.zenin.ampy.ui.components.DeviceCard
import com.zenin.ampy.ui.components.PowerDataPoint
import com.zenin.ampy.ui.components.ReadingGrid
import com.zenin.ampy.ui.components.ReadingTile
import com.zenin.ampy.ui.components.PrefItem
import com.zenin.ampy.ui.components.SegmentedGroup
import com.zenin.ampy.ui.components.SettingsAction
import com.zenin.ampy.ui.components.SwitchPref
import com.zenin.ampy.ui.components.page
import com.zenin.ampy.vm.BatteryInfoViewModel
import com.zenin.ampy.vm.BatteryLogViewModel
import com.zenin.ampy.vm.SettingsViewModel
import kotlinx.coroutines.delay
import java.text.NumberFormat

private const val MAX_CHART_POINTS = 36000

private enum class InfoDialog { CYCLES, VOLTAGE, CALIBRATE }

@Composable
fun Dashboard(
    batteryInfoViewModel: BatteryInfoViewModel,
    settingsViewModel: SettingsViewModel,
    batteryLogViewModel: BatteryLogViewModel,
    onOpenLogcatDetails: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenRootData: () -> Unit
) {
    val rootMode by settingsViewModel.rootMode.collectAsState()
    val isMultiply by batteryInfoViewModel.isMultiply.collectAsState()
    val isDualBatt by batteryInfoViewModel.isDualBatt.collectAsState()
    val selectedMagnitude by batteryInfoViewModel.selectedMagnitude.collectAsState()
    val refreshInterval by settingsViewModel.refreshInterval.collectAsState()
    val isPowerChartExpanded by settingsViewModel.isPowerChartExpanded.collectAsState()
    val isCelsius by settingsViewModel.isCelsius.collectAsState()
    val deviceInfo by batteryLogViewModel.deviceInfo.collectAsState()
    val batteryCapacityMah by batteryLogViewModel.batteryCapacityMah.collectAsStateWithLifecycle()
    var dialog by remember { mutableStateOf<InfoDialog?>(null) }
    val batteryInfoList = remember { mutableStateListOf<BatteryInfo>() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val powerDataPoints = remember { mutableStateListOf<PowerDataPoint>() }
    var powerStats by remember { mutableStateOf<PowerStats?>(null) }
    val statsHandle = remember { AmpyStatsNative.createStats(MAX_CHART_POINTS) }
    var chartStartTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    DisposableEffect(statsHandle) {
        onDispose { AmpyStatsNative.destroyStats(statsHandle) }
    }

    LaunchedEffect(lifecycleOwner, isCelsius) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            // Reset power chart data when entering foreground
            powerDataPoints.clear()
            AmpyStatsNative.resetStats(statsHandle)
            powerStats = null
            chartStartTime = System.currentTimeMillis()

            while (true) {
                val displayList = batteryInfoViewModel.getDisplayBatteryInfo()
                powerStats = collectPowerDataForChart(displayList, powerDataPoints, chartStartTime, statsHandle)
                batteryInfoList.clear()
                batteryInfoList.addAll(displayList)
                delay(refreshInterval.toLong())
            }
        }
    }

    LaunchedEffect(Unit) {
        batteryInfoViewModel.saveCycleCount()
    }

    fun find(type: BatteryInfoType) = batteryInfoList.find { it.type == type }
    val powerInfo = find(BatteryInfoType.POWER)
    val charging = powerInfo?.value?.let { NumberFormat.getInstance().parse(it)?.toFloat() }?.let { it > 0f } == true

    AppScaffold(
        title = stringResource(R.string.app_name),
        actions = { SettingsAction(onOpenSettings) }
    ) { padding ->
        LazyColumn(contentPadding = padding.page(), modifier = Modifier.fillMaxWidth()) {
            item {
                BatteryHero(
                    level = find(BatteryInfoType.LEVEL)?.value?.removeSuffix("%")?.trim()?.toIntOrNull(),
                    status = find(BatteryInfoType.STATUS)?.value,
                    power = powerInfo?.value,
                    charging = charging
                )
            }
            if (powerInfo != null) {
                item { Spacer(Modifier.height(12.dp)) }
                item {
                    CardWithPowerChart(
                        info = powerInfo,
                        powerData = powerDataPoints.toList(),
                        onResetData = {
                            powerDataPoints.clear()
                            AmpyStatsNative.resetStats(statsHandle)
                            powerStats = null
                            chartStartTime = System.currentTimeMillis()
                        },
                        isExpanded = isPowerChartExpanded,
                        isCelsius = isCelsius,
                        powerStats = powerStats,
                        onChartExpand = { settingsViewModel.setPowerChartExpanded(!isPowerChartExpanded) }
                    )
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
            item {
                val tiles = batteryInfoList
                    .filter { it.type !in setOf(BatteryInfoType.LEVEL, BatteryInfoType.STATUS, BatteryInfoType.POWER) }
                    .map { info ->
                        val action: (() -> Unit)? = when (info.type) {
                            BatteryInfoType.TEMP -> { { settingsViewModel.setIsCelsius(!isCelsius) } }
                            BatteryInfoType.CYCLE_COUNT -> { { dialog = InfoDialog.CYCLES } }
                            BatteryInfoType.VOLTAGE -> { { dialog = InfoDialog.VOLTAGE } }
                            BatteryInfoType.CURRENT -> { { dialog = InfoDialog.CALIBRATE } }
                            else -> null
                        }
                        @Composable { m: Modifier -> ReadingTile(info, m, action) }
                    }
                ReadingGrid(tiles)
            }
            if (rootMode) {
                item { Spacer(Modifier.height(12.dp)) }
                item {
                    SegmentedGroup(listOf {
                        PrefItem(
                            title = stringResource(R.string.all_battery_data),
                            summary = stringResource(R.string.all_battery_data_summary),
                            icon = R.drawable.build_24dp_1f1f1f_fill0_wght400_grad0_opsz24,
                            onClick = onOpenRootData
                        )
                    })
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
            item { DeviceCard(deviceInfo, batteryCapacityMah, onOpenLogcatDetails) }
        }
    }

    when (dialog) {
        InfoDialog.CYCLES -> InfoAlert(R.string.battery_cycle_count, R.string.battery_cycle_count_info) { dialog = null }
        InfoDialog.VOLTAGE -> InfoAlert(R.string.battery_voltage, R.string.wrong_battery_voltage_info) { dialog = null }
        InfoDialog.CALIBRATE -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(stringResource(R.string.calibrate_via_multiplier)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(stringResource(R.string.battery_current_info))
                    Spacer(Modifier.height(12.dp))
                    MultiplierSelector(
                        isMultiply = isMultiply,
                        onMultiplyChange = { batteryInfoViewModel.setMultiplierPrefs(it, selectedMagnitude) },
                        selectedMagnitude = selectedMagnitude,
                        onMagnitudeChange = { batteryInfoViewModel.setMultiplierPrefs(isMultiply, it) }
                    )
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider()
                    SwitchPref(
                        title = stringResource(R.string.dual_cell),
                        checked = isDualBatt,
                        onCheckedChange = { batteryInfoViewModel.setDualBatt(it) }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { dialog = null }) { Text(stringResource(R.string.close)) }
            },
            dismissButton = {
                TextButton(onClick = { batteryInfoViewModel.setMultiplierPrefs(true, 0) }) {
                    Text(stringResource(R.string.reset))
                }
            }
        )
        null -> Unit
    }
}

@Composable
fun InfoAlert(title: Int, text: Int, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(title)) },
        text = { Text(stringResource(text)) },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiplierSelector(
    isMultiply: Boolean,
    onMultiplyChange: (Boolean) -> Unit,
    selectedMagnitude: Int,
    onMagnitudeChange: (Int) -> Unit
) {
    val magnitudeOptions = listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9) // 10, 100, 1000, 10000 etc
    var isExpanded by remember { mutableStateOf(false) }

    Column {
        // Multiply/Divide
        Row(horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
            ToggleButton(
                checked = isMultiply,
                onCheckedChange = { onMultiplyChange(true) },
                shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                modifier = Modifier.weight(1f)
            ) { Text(stringResource(R.string.multiply)) }
            ToggleButton(
                checked = !isMultiply,
                onCheckedChange = { onMultiplyChange(false) },
                shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                modifier = Modifier.weight(1f)
            ) { Text(stringResource(R.string.divide)) }
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Choose multiplier in dropdown menu
        ExposedDropdownMenuBox(
            expanded = isExpanded,
            onExpandedChange = { isExpanded = it }
        ) {
            TextField(
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                    .fillMaxWidth(),
                readOnly = true,
                value = magnitudeLabel(selectedMagnitude),
                onValueChange = {},
                label = { Text(stringResource(R.string.multiplier)) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded)
                },
            )
            ExposedDropdownMenu(
                expanded = isExpanded,
                onDismissRequest = { isExpanded = false }
            ) {
                magnitudeOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(magnitudeLabel(option)) },
                        onClick = {
                            onMagnitudeChange(option)
                            isExpanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                    )
                }
            }
        }
    }
}

@Composable
private fun magnitudeLabel(magnitude: Int): String =
    if (magnitude == 0) stringResource(R.string.multiplier_automatic) else "10^$magnitude"

private fun collectPowerDataForChart(
    displayList: List<BatteryInfo>,
    powerDataPoints: MutableList<PowerDataPoint>,
    chartStartTime: Long,
    statsHandle: Long,
    maxDataPoints: Int = MAX_CHART_POINTS
): PowerStats? {
    val powerInfo = displayList.find { it.type == BatteryInfoType.POWER }
    val tempInfo = displayList.find { it.type == BatteryInfoType.TEMP }

    return powerInfo?.let { power ->
        try {
            val nf = NumberFormat.getInstance()
            val powerValue = nf.parse(power.value)?.toFloat() ?: 0f
            val tempValue = tempInfo?.value?.let { nf.parse(it)?.toFloat() } ?: 0f
            val currentTime = System.currentTimeMillis()
            val absolutePower = kotlin.math.abs(powerValue)

            powerDataPoints.add(PowerDataPoint(
                timestamp = currentTime - chartStartTime,
                power = absolutePower,
                temperature = tempValue
            ))

            // Keep only last N data points
            if (powerDataPoints.size > maxDataPoints) {
                powerDataPoints.removeAt(0)
            }

            AmpyStatsNative.pushStats(statsHandle, absolutePower) ?: run {
                // Kotlin fallback for devices where libampy_stats.so is unavailable.
                PowerStats(
                    average = powerDataPoints.sumOf { it.power.toDouble() }
                        .toFloat() / powerDataPoints.size,
                    peak = powerDataPoints.maxOf { it.power },
                    samples = powerDataPoints.size
                )
            }
        } catch (e: Exception) {
            // Ignore parsing errors
            null
        }
    }
}
