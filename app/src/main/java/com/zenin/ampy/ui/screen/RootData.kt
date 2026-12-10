package com.zenin.ampy.ui.screen

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.zenin.ampy.R
import com.zenin.ampy.data.repository.PowerSupply
import com.zenin.ampy.data.repository.RootFormat
import com.zenin.ampy.data.repository.RootRepository
import com.zenin.ampy.ui.components.AppScaffold
import com.zenin.ampy.ui.components.SectionHeader
import com.zenin.ampy.ui.components.getListItemShape
import com.zenin.ampy.ui.components.page
import com.zenin.ampy.vm.SettingsViewModel
import kotlinx.coroutines.delay

/** Every power_supply value the kernel exposes, read through su and refreshed live. */
@Composable
fun RootData(settingsViewModel: SettingsViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val refreshInterval by settingsViewModel.refreshInterval.collectAsState()
    var supplies by remember { mutableStateOf<List<PowerSupply>?>(null) }
    var changed by remember { mutableStateOf(emptySet<String>()) }
    var failed by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            // Root reads are slower than BatteryManager; never poll faster than once a second.
            while (true) {
                val fresh = RootRepository.readPowerSupplies()
                failed = fresh == null
                if (fresh != null) {
                    val old = supplies?.flatMap { s -> s.values.map { "${s.name}/${it.first}" to it.second } }?.toMap()
                    changed = if (old == null) emptySet() else fresh.flatMap { s ->
                        s.values.filter { (k, v) -> old["${s.name}/$k"].let { it != null && it != v } }
                            .map { "${s.name}/${it.first}" }
                    }.toSet()
                    supplies = fresh
                }
                delay(refreshInterval.toLong().coerceAtLeast(1000))
            }
        }
    }

    AppScaffold(
        title = stringResource(R.string.all_battery_data),
        onBack = onBack,
        actions = {
            IconButton(
                enabled = supplies != null,
                onClick = {
                    val text = RootFormat.dump(supplies.orEmpty())
                    context.startActivity(
                        Intent.createChooser(
                            Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text),
                            null
                        )
                    )
                }
            ) {
                Icon(painterResource(R.drawable.export_notes_24dp_1f1f1f_fill0_wght400_grad0_opsz24), stringResource(R.string.share_dump))
            }
        }
    ) { padding ->
        val list = supplies
        LazyColumn(contentPadding = padding.page(), modifier = Modifier.fillMaxWidth()) {
            if (list == null) {
                item {
                    Text(
                        stringResource(if (failed) R.string.root_read_failed else R.string.initializing),
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                return@LazyColumn
            }
            item { HealthCard(RootFormat.health(list)) }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(stringResource(R.string.search_values)) },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                )
            }
            supplyRows(list, query, changed)
        }
    }
}

/** One section per supply. Keys are positional: drivers may print a property twice (usb TYPE on onyx). */
internal fun LazyListScope.supplyRows(list: List<PowerSupply>, query: String, changed: Set<String>) {
    list.forEachIndexed { s, supply ->
        val rows = supply.values.filter { (k, v) ->
            query.isBlank() || k.contains(query, ignoreCase = true) || v.contains(query, ignoreCase = true)
        }
        if (rows.isEmpty()) return@forEachIndexed
        item(key = "h$s") { SectionHeader("${supply.name} · ${rows.size}") }
        items(rows.size, key = { "r$s-$it" }) { i ->
            val (key, raw) = rows[i]
            ValueRow(key, raw, "${supply.name}/$key" in changed, getListItemShape(i, rows.size))
        }
    }
}

@Composable
private fun HealthCard(h: com.zenin.ampy.data.repository.RootHealth) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(32.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.battery_health), style = MaterialTheme.typography.labelLarge)
            Text(
                h.healthPercent?.let { "%.1f%%".format(it) } ?: stringResource(R.string.unknown),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold
            )
            if (h.fullMah != null && h.designMah != null) {
                Text(stringResource(R.string.root_capacity_line, h.fullMah, h.designMah), style = MaterialTheme.typography.titleMedium)
            }
            listOfNotNull(
                h.cycles?.let { stringResource(R.string.battery_cycle_count) + ": " + it },
                h.bmsSoh?.let { stringResource(R.string.root_bms_soh, it) }
            ).forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable
private fun ValueRow(key: String, raw: String, changed: Boolean, shape: androidx.compose.ui.graphics.Shape) {
    val pretty = RootFormat.format(key, raw)
    Surface(
        shape = shape,
        color = if (changed) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceBright,
        modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                key,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            Column(Modifier.weight(1f)) {
                Text(
                    pretty ?: raw,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                    fontWeight = if (changed) FontWeight.Bold else null
                )
                if (pretty != null) {
                    Text(
                        raw,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
