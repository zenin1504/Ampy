package com.zenin.ampy.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** HyperOS-style card corner, used by every card in the app. */
val CardCorner = 18.dp
val CardShape = RoundedCornerShape(CardCorner)

/** Rows of one grouped card: only the card's outer corners are round, rows touch. */
fun getListItemShape(index: Int, size: Int): Shape {
    val top = if (index == 0) CardCorner else 0.dp
    val bottom = if (index == size - 1) CardCorner else 0.dp
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}
