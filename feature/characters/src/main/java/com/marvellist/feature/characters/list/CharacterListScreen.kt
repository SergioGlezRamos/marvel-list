package com.marvellist.feature.characters.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.ui.common.LoadingContent
import com.marvellist.core.ui.common.MessageContent
import com.marvellist.core.ui.common.UiState
import com.marvellist.core.ui.common.previewCharacter
import com.marvellist.core.ui.theme.MarvelListTheme
import com.marvellist.feature.characters.R

@Composable
internal fun CharacterListScreen(
    uiState: UiState<List<CharacterModel>>,
    query: String,
    onQueryChange: (String) -> Unit,
    onCharacterClick: (Int) -> Unit,
    onAboutClick: () -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = {
            CharacterListTopBar(
                query = query,
                onQueryChange = onQueryChange,
                onAboutClick = onAboutClick
            )
        }
    ) { innerPadding ->
        val modifier = Modifier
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
            is UiState.Success -> if (uiState.data.isEmpty()) {
                MessageContent(message = R.string.character_list_no_results, modifier = modifier)
            } else {
                CharacterList(
                    characters = uiState.data,
                    onCharacterClick = onCharacterClick,
                    contentPadding = innerPadding,
                    modifier = Modifier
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
    val listState = rememberSaveable(characters, saver = LazyListState.Saver) { LazyListState() }

    val layoutDirection = LocalLayoutDirection.current

    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(
            start = contentPadding.calculateStartPadding(layoutDirection) + 16.dp,
            top = contentPadding.calculateTopPadding() + 16.dp,
            end = contentPadding.calculateEndPadding(layoutDirection) + 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = characters, key = { it.id }) { character ->
            CharacterItem(character = character, onClick = { onCharacterClick(character.id) })
        }
    }
}

@Composable
private fun CharacterItem(character: CharacterModel, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = character.imageUrl,
                contentDescription = null,
                placeholder = painterResource(R.drawable.ic_placeholder),
                error = painterResource(R.drawable.ic_placeholder),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(80.dp)
            )
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                character.biography.fullName?.let { fullName ->
                    Text(
                        text = fullName,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun CharacterListScreenPreview() {
    MarvelListTheme {
        CharacterListScreen(
            uiState = UiState.Success(listOf(previewCharacter)),
            query = "",
            onQueryChange = {},
            onCharacterClick = {},
            onAboutClick = {},
            onRetry = {}
        )
    }
}
