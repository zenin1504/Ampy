package com.zenin.ampy.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zenin.ampy.R
import com.zenin.ampy.ui.components.AppScaffold
import com.zenin.ampy.ui.components.SettingsAction
import com.zenin.ampy.ui.components.getListItemShape
import com.zenin.ampy.ui.components.page
import com.zenin.ampy.vm.HistoryInfoViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun History(historyInfoViewModel: HistoryInfoViewModel, onOpenSettings: () -> Unit) {
    var showHelpDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val historyInfos by historyInfoViewModel.allHistoryInfos.collectAsState(emptyList())
    val firstHistoryInfo by historyInfoViewModel.getFirstHistoryInfo().collectAsState(initial = null)
    val lastHistoryInfo by historyInfoViewModel.getLastHistoryInfo().collectAsState(initial = null)
    val dayFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("EEE, HH:mm", Locale.getDefault()) }
    val newestFirst = historyInfos.asReversed()

    AppScaffold(
        title = stringResource(R.string.history),
        actions = {
            IconButton(onClick = { showExportDialog = true }) {
                Icon(painterResource(R.drawable.export_notes_24dp_1f1f1f_fill0_wght400_grad0_opsz24), stringResource(R.string.export))
            }
            IconButton(onClick = { showHelpDialog = true }) {
                Icon(painterResource(R.drawable.info_24dp_1f1f1f_fill0_wght400_grad0_opsz24), stringResource(R.string.about))
            }
            SettingsAction(onOpenSettings)
        }
    ) { padding ->
        LazyColumn(
            contentPadding = padding.page(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (newestFirst.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.no_history_yet),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            itemsIndexed(newestFirst) { index, info ->
                Surface(
                    shape = getListItemShape(index, newestFirst.size),
                    color = MaterialTheme.colorScheme.surfaceBright,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(52.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = MaterialShapes.Cookie6Sided.toShape(),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(52.dp)
                            ) {}
                            Text(
                                info.cycleCount.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(dayFormat.format(Date(info.date)), style = MaterialTheme.typography.titleMedium)
                            Text(
                                timeFormat.format(Date(info.date)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showHelpDialog) {
        InfoAlert(R.string.history, R.string.workmanager_for_charge_cycle) { showHelpDialog = false }
    }

    if (showExportDialog) {
        val firstDate = firstHistoryInfo?.date?.let { dayFormat.format(Date(it)) } ?: "N/A"
        val lastDate = lastHistoryInfo?.date?.let { dayFormat.format(Date(it)) } ?: "N/A"
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text(stringResource(R.string.export_history)) },
            text = { Text(stringResource(R.string.export_history_confirmation, firstDate, lastDate)) },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        historyInfoViewModel.exportHistoryToCsv(context)
                        Toast.makeText(context, context.getString(R.string.saved_to_downloads), Toast.LENGTH_SHORT).show()
                    }
                    showExportDialog = false
                }) { Text(stringResource(R.string.export)) }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) { Text(stringResource(android.R.string.cancel)) }
            }
        )
    }
}
