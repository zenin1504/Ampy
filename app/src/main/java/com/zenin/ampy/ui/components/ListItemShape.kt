package com.zenin.ampy.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

private val Outer = 24.dp
private val Inner = 6.dp

/** Expressive segmented-list shape: round outer corners, tight inner ones. */
fun getListItemShape(index: Int, size: Int): Shape {
    val top = if (index == 0) Outer else Inner
    val bottom = if (index == size - 1) Outer else Inner
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}
