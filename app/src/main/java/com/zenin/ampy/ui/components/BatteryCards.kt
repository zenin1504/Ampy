package com.zenin.ampy.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zenin.ampy.R
import com.zenin.ampy.data.model.BatteryInfo
import com.zenin.ampy.data.model.DeviceInfo

/** Big level card at the top of the Battery tab. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BatteryHero(level: Int?, status: String?, power: String?, charging: Boolean) {
    // Read in graphicsLayer so the spin redraws without recomposing; idle when not charging.
    val angle = if (charging) {
        rememberInfiniteTransition(label = "spin").animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(12_000, easing = LinearEasing), RepeatMode.Restart),
            label = "angle"
        )
    } else {
        null
    }
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(32.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = level?.toString() ?: "–",
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "%",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(start = 2.dp, bottom = 8.dp)
                        )
                    }
                    Text(
                        text = listOfNotNull(status, power).joinToString(" · "),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .graphicsLayer { rotationZ = angle?.value ?: 0f }
                        .clip(MaterialShapes.Cookie9Sided.toShape())
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(R.drawable.baseline_battery_saver_24),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .size(36.dp)
                            .graphicsLayer { rotationZ = -(angle?.value ?: 0f) }
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            LinearWavyProgressIndicator(
                progress = { (level ?: 0) / 100f },
                amplitude = { if (charging) 1f else 0f },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.fillMaxWidth().height(14.dp)
            )
        }
    }
}

/** One reading in the 2-column grid, with an optional action button. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ReadingTile(
    info: BatteryInfo,
    modifier: Modifier = Modifier,
    actionIcon: Int? = null,
    onAction: () -> Unit = {}
) {
    val label = info.customTitle ?: stringResource(info.type.titleRes)
    Surface(
        color = MaterialTheme.colorScheme.surfaceBright,
        shape = RoundedCornerShape(24.dp),
        modifier = modifier.heightIn(min = 92.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    info.value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (actionIcon != null) {
                FilledTonalIconButton(
                    onClick = onAction,
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(painterResource(actionIcon), contentDescription = label, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun ReadingGrid(tiles: List<@Composable (Modifier) -> Unit>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tiles.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { it(Modifier.weight(1f)) }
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
        shape = RoundedCornerShape(24.dp),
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
