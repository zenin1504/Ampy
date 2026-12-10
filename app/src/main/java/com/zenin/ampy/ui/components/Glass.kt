package com.zenin.ampy.ui.components

import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint

/** Extra bottom space pages leave for the floating tab bar (0 on pages without it). */
val LocalBottomBarInset = compositionLocalOf<Dp> { 0.dp }

/** Frosted glass: real blur on Android 12+, a near-opaque tint on older versions that cannot blur. */
@Composable
fun glassStyle(): HazeStyle {
    val c = MaterialTheme.colorScheme
    return HazeStyle(
        backgroundColor = c.surfaceContainer,
        tint = HazeTint(c.surfaceBright.copy(alpha = 0.55f)),
        blurRadius = 24.dp,
        noiseFactor = 0.04f,
        fallbackTint = HazeTint(c.surfaceBright.copy(alpha = 0.94f))
    )
}

/** Thin light rim along the glass edge, brighter at the top like a lit lens. */
@Composable
fun Modifier.glassRim(shape: Shape): Modifier {
    val light = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val top = Color.White.copy(alpha = if (light) 0.7f else 0.18f)
    val bottom = Color.White.copy(alpha = if (light) 0.15f else 0.04f)
    return border(1.dp, Brush.verticalGradient(listOf(top, bottom)), shape)
}
