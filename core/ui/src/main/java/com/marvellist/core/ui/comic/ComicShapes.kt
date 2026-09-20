package com.marvellist.core.ui.comic

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Star with many points, used for shouts and badges */
class BurstShape(
    private val points: Int = 14,
    private val innerRatio: Float = 0.78f
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val center = Offset(size.width / 2, size.height / 2)
        val path = Path()
        repeat(points * 2) { index ->
            val ratio = if (index % 2 == 0) 1f else innerRatio
            val angle = PI * index / points - PI / 2
            val x = center.x + center.x * ratio * cos(angle).toFloat()
            val y = center.y + center.y * ratio * sin(angle).toFloat()
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

/** Speech bubble with the tail at the top. The content needs [tail] of extra padding there */
class SpeechBubbleShape(
    private val tail: Dp = 18.dp,
    private val corner: Dp = 20.dp
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        with(density) {
            val top = tail.toPx()
            val start = corner.toPx() * 2
            val bubble = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(left = 0f, top = top, right = size.width, bottom = size.height),
                        radiusX = corner.toPx(),
                        radiusY = corner.toPx()
                    )
                )
            }
            val pointer = Path().apply {
                moveTo(start, top + 1)
                lineTo(start, 0f)
                lineTo(start + top * 2, top + 1)
                close()
            }
            Outline.Generic(Path.combine(PathOperation.Union, bubble, pointer))
        }
}
