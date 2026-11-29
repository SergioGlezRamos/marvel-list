package com.marvellist.feature.characters.list

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.PowerStat
import com.marvellist.core.ui.comic.comicPanel
import com.marvellist.core.ui.theme.MarvelListTheme
import com.marvellist.feature.characters.R
import com.marvellist.core.domain.model.Alignment as Side

/** What was understood from the text. Clicking on a chip removes that part of the filter */
@Composable
internal fun FilterChips(
    filter: CharacterFilter,
    onFilterChange: (CharacterFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        filter.alignment?.let { side ->
            FilterChip(
                text = stringResource(side.label()),
                onRemove = { onFilterChange(filter.copy(alignment = null)) }
            )
        }
        filter.affiliation?.let { team ->
            FilterChip(text = team, onRemove = { onFilterChange(filter.copy(affiliation = null)) })
        }
        filter.highStats.forEach { stat ->
            FilterChip(
                text = stringResource(R.string.character_list_filter_high, stringResource(stat.label())),
                onRemove = { onFilterChange(filter.copy(highStats = filter.highStats - stat)) }
            )
        }
        filter.lowStats.forEach { stat ->
            FilterChip(
                text = stringResource(R.string.character_list_filter_low, stringResource(stat.label())),
                onRemove = { onFilterChange(filter.copy(lowStats = filter.lowStats - stat)) }
            )
        }
    }
}

@Composable
private fun FilterChip(text: String, onRemove: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .comicPanel(color = MaterialTheme.colorScheme.secondary, shadow = 3.dp)
            .clickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.character_list_remove_filter),
                onClick = onRemove
            )
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSecondary
        )
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@StringRes
private fun Side.label(): Int = when (this) {
    Side.GOOD -> R.string.character_list_filter_good
    Side.BAD -> R.string.character_list_filter_bad
    Side.NEUTRAL -> R.string.character_list_filter_neutral
}

@StringRes
private fun PowerStat.label(): Int = when (this) {
    PowerStat.INTELLIGENCE -> R.string.character_detail_intelligence
    PowerStat.STRENGTH -> R.string.character_detail_strength
    PowerStat.SPEED -> R.string.character_detail_speed
    PowerStat.DURABILITY -> R.string.character_detail_durability
    PowerStat.POWER -> R.string.character_detail_power
    PowerStat.COMBAT -> R.string.character_detail_combat
}

@Preview
@Composable
private fun FilterChipsPreview() {
    MarvelListTheme {
        FilterChips(
            filter = CharacterFilter(
                alignment = Side.BAD,
                highStats = setOf(PowerStat.STRENGTH),
                lowStats = setOf(PowerStat.SPEED),
                affiliation = "Avengers"
            ),
            onFilterChange = {}
        )
    }
}
