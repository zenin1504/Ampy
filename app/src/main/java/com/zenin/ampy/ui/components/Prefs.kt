package com.zenin.ampy.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(start = 20.dp, top = 24.dp, bottom = 8.dp)
    )
}

/** A column of rows drawn as one segmented card. */
@Composable
fun SegmentedGroup(items: List<@Composable () -> Unit>) {
    Column {
        items.forEachIndexed { index, item ->
            Surface(
                shape = getListItemShape(index, items.size),
                color = MaterialTheme.colorScheme.surfaceBright,
                modifier = Modifier.fillMaxWidth()
            ) { item() }
        }
    }
}

@Composable
fun PrefIcon(@DrawableRes icon: Int) {
    Icon(
        painterResource(icon),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(24.dp)
    )
}

@Composable
fun PrefItem(
    title: String,
    @DrawableRes icon: Int? = null,
    summary: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    below: (@Composable ColumnScope.() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null && enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .alpha(if (enabled) 1f else 0.5f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            PrefIcon(icon)
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f)) {
            if (title.isNotEmpty()) Text(title, style = MaterialTheme.typography.titleMedium)
            if (summary != null) {
                Text(
                    summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            below?.invoke(this)
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        } else if (onClick != null && below == null) {
            Chevron()
        }
    }
}

@Composable
fun SwitchPref(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    @DrawableRes icon: Int? = null,
    summary: String? = null,
    enabled: Boolean = true
) {
    PrefItem(
        title = title,
        icon = icon,
        summary = summary,
        enabled = enabled,
        onClick = { onCheckedChange(!checked) },
        trailing = { CustomSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled) }
    )
}

@Composable
fun SliderPref(
    title: String,
    @DrawableRes icon: Int,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0
) {
    PrefItem(title = title, icon = icon, below = {
        Slider(value = value, onValueChange = onValueChange, valueRange = valueRange, steps = steps)
    })
}

/** HyperOS-style ">" for rows that open something. */
@Composable
fun Chevron() {
    Icon(
        painterResource(com.zenin.ampy.R.drawable.keyboard_arrow_down_24dp_1f1f1f_fill0_wght400_grad0_opsz24),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.outline,
        modifier = Modifier.padding(start = 8.dp).size(20.dp).rotate(-90f)
    )
}

/** Checkmark for a selected FilterChip; nothing when unselected. */
@Composable
fun ChipCheck(selected: Boolean) {
    if (selected) {
        Icon(
            painterResource(com.zenin.ampy.R.drawable.check_24dp_1f1f1f_fill0_wght400_grad0_opsz24),
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
    }
}
