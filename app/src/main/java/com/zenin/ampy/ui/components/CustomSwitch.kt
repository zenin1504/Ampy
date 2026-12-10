package com.zenin.ampy.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** HyperOS-style pill switch: filled track, round thumb that slides, no icons. */
@Composable
fun CustomSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val c = MaterialTheme.colorScheme
    val light = c.surface.luminance() > 0.5f
    val motion = spring<androidx.compose.ui.unit.Dp>(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)
    val thumbX by animateDpAsState(if (checked) 22.dp else 0.dp, motion, label = "thumb")
    val track by animateColorAsState(if (checked) c.onSurface else c.surfaceContainerHighest, label = "track")
    val thumb by animateColorAsState(
        when {
            checked -> c.surfaceBright
            light -> Color.White
            else -> c.outline
        },
        label = "thumbColor"
    )
    Box(
        modifier
            .size(width = 52.dp, height = 30.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(CircleShape)
            .background(track)
            .then(
                if (onCheckedChange != null) {
                    Modifier.toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
                } else Modifier
            )
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .offset(x = thumbX)
                .size(24.dp)
                .shadow(if (light) 2.dp else 0.dp, CircleShape)
                .background(thumb, CircleShape)
        )
    }
}

@Preview
@Composable
fun PreviewCustomSwitch() {
    CustomSwitch(checked = true, onCheckedChange = {})
}

@Preview
@Composable
fun PreviewCustomSwitchUnchecked() {
    CustomSwitch(checked = false, onCheckedChange = {})
}
