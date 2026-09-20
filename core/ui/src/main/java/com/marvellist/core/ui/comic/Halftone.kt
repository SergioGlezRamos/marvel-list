package com.marvellist.core.ui.comic

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private const val DOTS_ALPHA = 0.08f
private const val RADIUS_RATIO = 0.16f
private const val NEAR = 0.25f
private const val FAR = 0.75f

/** Background of printed dots. Only one tile is drawn and then it is repeated */
@Composable
fun Modifier.halftone(
    color: Color = MaterialTheme.colorScheme.onBackground.copy(alpha = DOTS_ALPHA),
    spacing: Dp = 14.dp
): Modifier = drawWithCache {
    val side = spacing.toPx().roundToInt().coerceAtLeast(1)
    val tile = ImageBitmap(width = side, height = side)
    val paint = Paint().apply { this.color = color }
    Canvas(tile).apply {
        drawCircle(center = Offset(side * NEAR, side * NEAR), radius = side * RADIUS_RATIO, paint = paint)
        drawCircle(center = Offset(side * FAR, side * FAR), radius = side * RADIUS_RATIO, paint = paint)
    }
    val brush = ShaderBrush(ImageShader(tile, TileMode.Repeated, TileMode.Repeated))
    onDrawBehind { drawRect(brush) }
}
