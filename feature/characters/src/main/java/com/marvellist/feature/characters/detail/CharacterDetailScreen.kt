package com.marvellist.feature.characters.detail

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.marvellist.core.domain.model.BiographyModel
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.model.PowerStatsModel
import com.marvellist.core.ui.comic.ComicText
import com.marvellist.core.ui.comic.InkWidth
import com.marvellist.core.ui.comic.SpeechBubbleShape
import com.marvellist.core.ui.comic.comicPanel
import com.marvellist.core.ui.comic.halftone
import com.marvellist.core.ui.common.LoadingContent
import com.marvellist.core.ui.common.MarvelTopBar
import com.marvellist.core.ui.common.MessageContent
import com.marvellist.core.ui.common.UiState
import com.marvellist.core.ui.common.previewCharacter
import com.marvellist.core.ui.theme.ComicBlue
import com.marvellist.core.ui.theme.ComicGreen
import com.marvellist.core.ui.theme.ComicOrange
import com.marvellist.core.ui.theme.ComicPurple
import com.marvellist.core.ui.theme.ComicRed
import com.marvellist.core.ui.theme.ComicYellow
import com.marvellist.core.ui.theme.MarvelListTheme
import com.marvellist.core.ui.theme.PanelColors
import com.marvellist.feature.characters.R

private const val MAX_STAT = 100f
private const val COVER_RATIO = 0.85f
private const val NAME_WIDTH_RATIO = 6.5f
private val BubbleTail = 18.dp

@Composable
internal fun CharacterDetailScreen(
    uiState: UiState<CharacterModel>,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            MarvelTopBar(
                title = { Text(text = stringResource(R.string.character_detail_title)) },
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        when (uiState) {
            is UiState.Loading -> LoadingContent(Modifier.halftone().padding(innerPadding))
            is UiState.Error -> MessageContent(
                message = uiState.message,
                modifier = Modifier.halftone().padding(innerPadding)
            )
            is UiState.Success -> CharacterDetail(
                character = uiState.data,
                contentPadding = innerPadding
            )
        }
    }
}

@Composable
private fun CharacterDetail(character: CharacterModel, contentPadding: PaddingValues) {
    Column(
        verticalArrangement = Arrangement.spacedBy(28.dp),
        modifier = Modifier
            .halftone()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Cover(character = character)
        PowerStats(powerStats = character.powerStats)
        Biography(biography = character.biography)
        character.affiliations?.let { Affiliations(affiliations = it) }
    }
}

@Composable
private fun Cover(character: CharacterModel) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(COVER_RATIO)
            .comicPanel(color = PanelColors[character.id % PanelColors.size], shadow = 7.dp)
            .padding(InkWidth)
    ) {
        AsyncImage(
            model = character.imageUrl,
            contentDescription = null,
            placeholder = painterResource(R.drawable.ic_placeholder),
            error = painterResource(R.drawable.ic_placeholder),
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize()
        )
        ComicText(
            text = character.name,
            style = MaterialTheme.typography.displayMedium,
            outline = 8.dp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        )
    }
}

@Composable
private fun PowerStats(powerStats: PowerStatsModel) {
    Panel(title = R.string.character_detail_power_stats_title) {
        PowerStat(R.string.character_detail_intelligence, powerStats.intelligence, ComicBlue)
        PowerStat(R.string.character_detail_strength, powerStats.strength, ComicRed)
        PowerStat(R.string.character_detail_speed, powerStats.speed, ComicYellow)
        PowerStat(R.string.character_detail_durability, powerStats.durability, ComicGreen)
        PowerStat(R.string.character_detail_power, powerStats.power, ComicPurple)
        PowerStat(R.string.character_detail_combat, powerStats.combat, ComicOrange)
    }
}

@Composable
private fun PowerStat(@StringRes name: Int, value: Int, color: Color) {
    // The column grows with the font size of the user
    val fontSize = MaterialTheme.typography.bodyLarge.fontSize
    val nameWidth = with(LocalDensity.current) { fontSize.toDp() } * NAME_WIDTH_RATIO

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics(mergeDescendants = true) {}
    ) {
        Text(text = stringResource(name), modifier = Modifier.width(nameWidth))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(18.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = value / MAX_STAT)
                    .background(color)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(width = 2.dp, color = MaterialTheme.colorScheme.outline)
            )
        }
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.End,
            modifier = Modifier.width(48.dp)
        )
    }
}

@Composable
private fun Biography(biography: BiographyModel) {
    val lines = listOfNotNull(
        biography.fullName?.let { stringResource(R.string.character_detail_full_name, it) },
        biography.aliases.takeIf { it.isNotEmpty() }
            ?.let { stringResource(R.string.character_detail_aliases, it.joinToString()) },
        biography.placeOfBirth?.let { stringResource(R.string.character_detail_place_of_birth, it) },
        biography.firstAppearance?.let { stringResource(R.string.character_detail_first_appearance, it) },
        biography.alignment?.let { stringResource(R.string.character_detail_alignment, it) }
    )
    if (lines.isNotEmpty()) {
        Panel(title = R.string.character_detail_biography_title) {
            lines.forEach { Text(text = it) }
        }
    }
}

@Composable
private fun Affiliations(affiliations: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        PanelTitle(title = R.string.character_detail_affiliations_title)
        Text(
            text = affiliations,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .comicPanel(shape = SpeechBubbleShape(tail = BubbleTail))
                .padding(top = BubbleTail)
                .padding(16.dp)
        )
    }
}

@Composable
private fun Panel(@StringRes title: Int, content: @Composable ColumnScope.() -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .comicPanel()
            .padding(16.dp)
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            PanelTitle(title = title)
            content()
        }
    }
}

@Composable
private fun PanelTitle(@StringRes title: Int) {
    Text(
        text = stringResource(title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSecondary,
        modifier = Modifier
            .comicPanel(color = MaterialTheme.colorScheme.secondary, shadow = 0.dp)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

@Preview
@Composable
private fun CharacterDetailScreenPreview() {
    MarvelListTheme {
        CharacterDetailScreen(uiState = UiState.Success(previewCharacter), onBackClick = {})
    }
}
