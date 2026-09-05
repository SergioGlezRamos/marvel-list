package com.marvellist.core.ui.comic

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Lettering with an ink outline, for titles that go over images or colors */
@Composable
fun ComicText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium,
    color: Color = MaterialTheme.colorScheme.secondary,
    outline: Dp = 6.dp,
    textAlign: TextAlign? = null
) {
    val stroke = with(LocalDensity.current) { Stroke(width = outline.toPx(), join = StrokeJoin.Round) }
    Box(modifier = modifier) {
        // The outline repeats the text, so screen readers must ignore it
        Text(
            text = text,
            style = style.copy(drawStyle = stroke),
            color = MaterialTheme.colorScheme.outline,
            textAlign = textAlign,
            modifier = Modifier.clearAndSetSemantics {}
        )
        Text(text = text, style = style, color = color, textAlign = textAlign)
    }
}
