package com.zenin.ampy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zenin.ampy.R
import com.zenin.ampy.data.model.BatteryInfo
import com.zenin.ampy.data.model.DeviceInfo

/** Big level card at the top of the Battery tab. */
@Composable
fun BatteryHero(level: Int?, status: String?, power: String?, charging: Boolean) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceBright,
        shape = CardShape,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (level != null) "$level%" else "–",
                        style = MaterialTheme.typography.displayLargeEmphasized
                    )
                    Text(
                        text = listOfNotNull(status, power).joinToString(" · "),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    Modifier
                        .size(80.dp)
                        .background(
                            if (charging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                            (if (charging) MaterialShapes.Sunny else MaterialShapes.Cookie9Sided).toShape()
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(R.drawable.baseline_battery_saver_24),
                        contentDescription = null,
                        tint = if (charging) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            // Wavy while charging, a straight line otherwise.
            LinearWavyProgressIndicator(
                progress = { (level ?: 0) / 100f },
                amplitude = { if (charging) 1f else 0f },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** One reading in the 2-column grid; the whole tile is the tap target when there is an action. */
@Composable
fun ReadingTile(info: BatteryInfo, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceBright,
        shape = CardShape,
        modifier = modifier
    ) {
        Column(
            Modifier
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(16.dp)
        ) {
            Text(
                info.customTitle ?: stringResource(info.type.shortRes),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                info.value,
                style = MaterialTheme.typography.titleLargeEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ReadingGrid(tiles: List<@Composable (Modifier) -> Unit>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tiles.chunked(2).forEach { row ->
            // Same height for both tiles in a row, so the grid stays even.
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { it(Modifier.weight(1f).fillMaxHeight()) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** Device summary; tappable when it leads to the logcat details page. */
@Composable
fun DeviceCard(deviceInfo: DeviceInfo, capacityMah: String?, onClick: (() -> Unit)? = null) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceBright,
        shape = CardShape,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PrefIcon(R.drawable.mobile_gear_24dp_1f1f1f_fill0_wght400_grad0_opsz24)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(deviceInfo.model, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOf(
                        deviceInfo.manufacturer,
                        stringResource(R.string.android_version, deviceInfo.androidVersion, deviceInfo.apiLevel),
                        deviceInfo.batteryTechnology
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    if (capacityMah != null) {
                        stringResource(R.string.capacity_short) + ": " +
                            stringResource(R.string.capacity_from_logcat_value, capacityMah)
                    } else {
                        stringResource(R.string.capacity_unavailable)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (onClick != null) {
                Icon(
                    painterResource(R.drawable.keyboard_arrow_down_24dp_1f1f1f_fill0_wght400_grad0_opsz24),
                    contentDescription = stringResource(R.string.view_logcat_details),
                    modifier = Modifier.rotate(-90f),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
