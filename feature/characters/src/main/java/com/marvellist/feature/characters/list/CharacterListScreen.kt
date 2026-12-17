package com.marvellist.feature.characters.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.model.SearchResult
import com.marvellist.core.domain.search.AiStatus
import com.marvellist.core.ui.comic.InkWidth
import com.marvellist.core.ui.comic.comicPanel
import com.marvellist.core.ui.comic.halftone
import com.marvellist.core.ui.common.LoadingContent
import com.marvellist.core.ui.common.MessageContent
import com.marvellist.core.ui.common.UiState
import com.marvellist.core.ui.common.previewCharacter
import com.marvellist.core.ui.theme.MarvelListTheme
import com.marvellist.core.ui.theme.PanelColors
import com.marvellist.feature.characters.R

private const val PANEL_RATIO = 0.75f

@Composable
internal fun CharacterListScreen(
    uiState: UiState<SearchResult>,
    query: String,
    aiState: AiState,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onFilterChange: (CharacterFilter) -> Unit,
    onDownloadAi: () -> Unit,
    onCharacterClick: (Int) -> Unit,
    onAboutClick: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = {
            Column {
                CharacterListTopBar(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = onSearch,
                    onAboutClick = onAboutClick
                )
                val result = (uiState as? UiState.Success)?.data
                val interpretation = result?.interpretation?.takeUnless { it.filter.isEmpty }
                val isUnknownText = result != null && result.characters.isEmpty() && query.isNotBlank()
                if (interpretation != null || (isUnknownText && aiState.status != AiStatus.UNAVAILABLE)) {
                    PhraseBar(
                        interpretation = interpretation,
                        aiState = aiState,
                        onFilterChange = onFilterChange,
                        onDownloadAi = onDownloadAi
                    )
                }
            }
        }
    ) { innerPadding ->
        val modifier = Modifier
            .halftone()
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)
            .imePadding()
        when (uiState) {
            is UiState.Loading -> LoadingContent(modifier)
            is UiState.Error -> MessageContent(
                message = uiState.message,
                modifier = modifier,
                onRetry = onRetry
            )
            is UiState.Success -> if (uiState.data.characters.isEmpty()) {
                MessageContent(message = R.string.character_list_no_results, modifier = modifier)
            } else {
                CharacterList(
                    characters = uiState.data.characters,
                    onCharacterClick = onCharacterClick,
                    contentPadding = innerPadding,
                    modifier = Modifier
                        .halftone()
                        .consumeWindowInsets(innerPadding)
                        .imePadding()
                )
            }
        }
    }
}

@Composable
private fun CharacterList(
    characters: List<CharacterModel>,
    onCharacterClick: (Int) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    // A new search starts from the top instead of following the item that was visible
    val gridState = rememberSaveable(characters, saver = LazyGridState.Saver) { LazyGridState() }

    val layoutDirection = LocalLayoutDirection.current

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        modifier = modifier,
        state = gridState,
        contentPadding = PaddingValues(
            start = contentPadding.calculateStartPadding(layoutDirection) + 16.dp,
            top = contentPadding.calculateTopPadding() + 16.dp,
            end = contentPadding.calculateEndPadding(layoutDirection) + 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(items = characters, key = { it.id }) { character ->
            CharacterPanel(character = character, onClick = { onCharacterClick(character.id) })
        }
    }
}

@Composable
private fun CharacterPanel(character: CharacterModel, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .aspectRatio(PANEL_RATIO)
            .comicPanel(color = PanelColors[character.id % PanelColors.size])
            .clickable(role = Role.Button, onClick = onClick)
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
        Caption(character = character, modifier = Modifier.align(Alignment.BottomStart))
    }
}

@Composable
private fun Caption(character: CharacterModel, modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.outline
    val color = MaterialTheme.colorScheme.onSecondary
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondary)
            .drawBehind { drawRect(color = ink, size = Size(size.width, InkWidth.toPx())) }
            .padding(start = 8.dp, top = 8.dp, end = 8.dp, bottom = 6.dp)
    ) {
        Text(
            text = character.name,
            style = MaterialTheme.typography.titleLarge,
            color = color,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        character.biography.fullName?.let { fullName ->
            Text(
                text = fullName,
                style = MaterialTheme.typography.bodySmall,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview
@Composable
private fun CharacterListScreenPreview() {
    MarvelListTheme {
        CharacterListScreen(
            uiState = UiState.Success(SearchResult(listOf(previewCharacter))),
            query = "",
            aiState = AiState(),
            onQueryChange = {},
            onSearch = {},
            onFilterChange = {},
            onDownloadAi = {},
            onCharacterClick = {},
            onAboutClick = {},
            onRetry = {}
        )
    }
}
