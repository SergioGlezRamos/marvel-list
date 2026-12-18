package com.marvellist.feature.characters.list

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.marvellist.core.ui.common.MarvelTopBar
import com.marvellist.core.ui.theme.Paper
import com.marvellist.core.ui.theme.White
import com.marvellist.feature.characters.R

@Composable
internal fun CharacterListTopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onAboutClick: () -> Unit
) {
    var isSearching by rememberSaveable { mutableStateOf(query.isNotEmpty()) }

    if (isSearching) {
        val closeSearch = {
            isSearching = false
            onQueryChange("")
        }
        BackHandler(onBack = closeSearch)
        MarvelTopBar(
            title = { SearchField(initialQuery = query, onQueryChange = onQueryChange, onSearch = onSearch) },
            onBackClick = closeSearch,
            backDescription = stringResource(R.string.character_list_close_search)
        )
    } else {
        MarvelTopBar(
            title = { Text(text = stringResource(R.string.character_list_title)) },
            actions = {
                IconButton(onClick = { isSearching = true }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = stringResource(R.string.character_list_search)
                    )
                }
                IconButton(onClick = onAboutClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_about),
                        contentDescription = stringResource(R.string.character_list_about),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        )
    }
}

@Composable
private fun SearchField(initialQuery: String, onQueryChange: (String) -> Unit, onSearch: () -> Unit) {
    // The text is kept here so typing never waits for the ViewModel
    var text by rememberSaveable { mutableStateOf(initialQuery) }
    var hasRequestedFocus by rememberSaveable { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    fun updateText(newText: String) {
        text = newText
        onQueryChange(newText)
    }

    LaunchedEffect(Unit) {
        if (!hasRequestedFocus) {
            focusRequester.requestFocus()
            hasRequestedFocus = true
        }
    }

    TextField(
        value = text,
        onValueChange = ::updateText,
        placeholder = { Text(text = stringResource(R.string.character_list_search_hint)) },
        textStyle = MaterialTheme.typography.bodyLarge,
        singleLine = true,
        trailingIcon = {
            if (text.isNotEmpty()) {
                IconButton(onClick = { updateText("") }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.character_list_clear_search)
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = {
                focusManager.clearFocus()
                onSearch()
            }
        ),
        colors = TextFieldDefaults.colors(
            focusedTextColor = White,
            unfocusedTextColor = White,
            cursorColor = White,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedPlaceholderColor = Paper,
            unfocusedPlaceholderColor = Paper,
            focusedTrailingIconColor = White,
            unfocusedTrailingIconColor = White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
    )
}
