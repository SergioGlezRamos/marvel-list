package com.marvellist.core.ui.comic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val InkWidth = 3.dp

/** Panel with an ink border and a hard shadow, like the ones of a printed comic */
@Composable
fun Modifier.comicPanel(
    color: Color = MaterialTheme.colorScheme.surface,
    shape: Shape = RectangleShape,
    shadow: Dp = 5.dp
): Modifier {
    val ink = MaterialTheme.colorScheme.outline
    return this
        .drawBehind {
            val outline = shape.createOutline(size, layoutDirection, this)
            translate(left = shadow.toPx(), top = shadow.toPx()) {
                drawOutline(outline = outline, color = ink)
            }
        }
        .clip(shape)
        .background(color)
        .border(width = InkWidth, color = ink, shape = shape)
}
