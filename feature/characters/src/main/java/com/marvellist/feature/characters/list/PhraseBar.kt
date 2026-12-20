package com.marvellist.feature.characters.list

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marvellist.core.domain.model.Alignment
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.search.AiStatus
import com.marvellist.core.domain.search.Interpretation
import com.marvellist.core.domain.search.InterpreterSource
import com.marvellist.core.ui.comic.ComicButton
import com.marvellist.core.ui.theme.MarvelListTheme
import com.marvellist.feature.characters.R

/** What was understood from a phrase, who understood it and, if the phone can, how to get Gemini Nano */
@Composable
internal fun PhraseBar(
    interpretation: Interpretation?,
    aiState: AiState,
    onFilterChange: (CharacterFilter) -> Unit,
    onDownloadAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (interpretation != null) {
            FilterChips(filter = interpretation.filter, onFilterChange = onFilterChange)
        }
        messageFor(interpretation, aiState)?.let { message ->
            Text(
                text = stringResource(message),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (aiState.status == AiStatus.DOWNLOADABLE) {
            ComicButton(text = stringResource(R.string.character_list_ai_download), onClick = onDownloadAi)
        }
    }
}

@StringRes
private fun messageFor(interpretation: Interpretation?, aiState: AiState): Int? = when {
    aiState.isReading -> R.string.character_list_ai_reading
    interpretation?.source == InterpreterSource.GEMINI_NANO -> R.string.character_list_read_by_ai
    aiState.status == AiStatus.DOWNLOADING -> R.string.character_list_ai_downloading
    aiState.status == AiStatus.READY -> R.string.character_list_ai_hint
    interpretation != null -> R.string.character_list_read_by_keywords
    else -> null
}

@Preview
@Composable
private fun PhraseBarPreview() {
    MarvelListTheme {
        PhraseBar(
            interpretation = Interpretation(
                filter = CharacterFilter(alignment = Alignment.BAD),
                source = InterpreterSource.KEYWORDS
            ),
            aiState = AiState(status = AiStatus.DOWNLOADABLE),
            onFilterChange = {},
            onDownloadAi = {}
        )
    }
}
