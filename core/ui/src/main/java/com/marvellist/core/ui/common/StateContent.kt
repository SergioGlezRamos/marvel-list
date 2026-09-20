package com.marvellist.core.ui.common

import androidx.annotation.StringRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marvellist.core.ui.R
import com.marvellist.core.ui.comic.BurstShape
import com.marvellist.core.ui.comic.ComicButton
import com.marvellist.core.ui.comic.ComicText
import com.marvellist.core.ui.comic.SpeechBubbleShape
import com.marvellist.core.ui.comic.comicPanel
import com.marvellist.core.ui.theme.MarvelListTheme

private const val TURN_MILLIS = 6000
private const val FULL_TURN = 360f
private val BubbleTail = 18.dp

@Composable
fun LoadingContent(modifier: Modifier = Modifier) {
    val rotation by rememberInfiniteTransition(label = "loading").animateFloat(
        initialValue = 0f,
        targetValue = FULL_TURN,
        animationSpec = infiniteRepeatable(tween(durationMillis = TURN_MILLIS, easing = LinearEasing)),
        label = "burst"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .graphicsLayer { rotationZ = rotation }
                .comicPanel(color = MaterialTheme.colorScheme.primary, shape = BurstShape(), shadow = 0.dp)
        )
        ComicText(text = stringResource(R.string.loading))
    }
}

@Composable
fun MessageContent(
    @StringRes message: Int,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(width = 240.dp, height = 170.dp)
                .comicPanel(color = MaterialTheme.colorScheme.primary, shape = BurstShape())
        ) {
            ComicText(text = stringResource(R.string.message_title), style = MaterialTheme.typography.displaySmall)
        }
        Text(
            text = stringResource(message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .comicPanel(shape = SpeechBubbleShape(tail = BubbleTail))
                .padding(top = BubbleTail)
                .padding(20.dp)
        )
        if (onRetry != null) {
            ComicButton(text = stringResource(R.string.error_retry), onClick = onRetry)
        }
    }
}

@Preview
@Composable
private fun LoadingContentPreview() {
    MarvelListTheme { LoadingContent() }
}

@Preview
@Composable
private fun MessageContentPreview() {
    MarvelListTheme { MessageContent(message = R.string.error_no_internet, onRetry = {}) }
}
