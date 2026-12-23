package com.zenin.ampy.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Outer corner of every card in the app. */
val CardCorner = 24.dp
private val InnerCorner = 4.dp
val CardShape = RoundedCornerShape(CardCorner)

/** Rows of one grouped card: large outer corners, small corners between rows. */
fun getListItemShape(index: Int, size: Int): Shape {
    val top = if (index == 0) CardCorner else InnerCorner
    val bottom = if (index == size - 1) CardCorner else InnerCorner
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}
