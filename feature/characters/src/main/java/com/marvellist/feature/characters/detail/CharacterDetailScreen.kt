package com.marvellist.feature.characters.detail

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.marvellist.core.domain.model.BiographyModel
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.model.PowerStatsModel
import com.marvellist.core.ui.common.LoadingContent
import com.marvellist.core.ui.common.MarvelTopBar
import com.marvellist.core.ui.common.MessageContent
import com.marvellist.core.ui.common.UiState
import com.marvellist.core.ui.common.previewCharacter
import com.marvellist.core.ui.theme.DarkGrey
import com.marvellist.core.ui.theme.MarvelListTheme
import com.marvellist.core.ui.theme.White
import com.marvellist.feature.characters.R

private const val MAX_STAT = 100f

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
            is UiState.Loading -> LoadingContent(Modifier.padding(innerPadding))
            is UiState.Error -> MessageContent(
                message = uiState.message,
                modifier = Modifier.padding(innerPadding)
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
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
    ) {
        Header(character = character)
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            PowerStats(powerStats = character.powerStats)
            Biography(biography = character.biography)
            character.affiliations?.let { affiliations ->
                Section(title = R.string.character_detail_affiliations_title) {
                    Text(text = affiliations)
                }
            }
        }
    }
}

@Composable
private fun Header(character: CharacterModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DarkGrey)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = character.imageUrl,
            contentDescription = character.name,
            placeholder = painterResource(R.drawable.ic_placeholder),
            error = painterResource(R.drawable.ic_placeholder),
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(width = 125.dp, height = 170.dp)
        )
        Text(
            text = character.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = White
        )
    }
}

@Composable
private fun PowerStats(powerStats: PowerStatsModel) {
    Section(title = R.string.character_detail_power_stats_title) {
        PowerStat(name = R.string.character_detail_intelligence, value = powerStats.intelligence)
        PowerStat(name = R.string.character_detail_strength, value = powerStats.strength)
        PowerStat(name = R.string.character_detail_speed, value = powerStats.speed)
        PowerStat(name = R.string.character_detail_durability, value = powerStats.durability)
        PowerStat(name = R.string.character_detail_power, value = powerStats.power)
        PowerStat(name = R.string.character_detail_combat, value = powerStats.combat)
    }
}

@Composable
private fun PowerStat(@StringRes name: Int, value: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = stringResource(name), modifier = Modifier.width(110.dp))
        LinearProgressIndicator(
            progress = { value / MAX_STAT },
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            drawStopIndicator = {},
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value.toString(),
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
        Section(title = R.string.character_detail_biography_title) {
            lines.forEach { Text(text = it) }
        }
    }
}

@Composable
private fun Section(@StringRes title: Int, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        content()
    }
}

@Preview
@Composable
private fun CharacterDetailScreenPreview() {
    MarvelListTheme {
        CharacterDetailScreen(uiState = UiState.Success(previewCharacter), onBackClick = {})
    }
}
