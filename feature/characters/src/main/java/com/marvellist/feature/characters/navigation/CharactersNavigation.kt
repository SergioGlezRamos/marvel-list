package com.marvellist.feature.characters.navigation

import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.marvellist.feature.characters.detail.CharacterDetailScreen
import com.marvellist.feature.characters.detail.CharacterDetailViewModel
import com.marvellist.feature.characters.list.CharacterListScreen
import com.marvellist.feature.characters.list.CharacterViewModel
import kotlinx.serialization.Serializable

@Serializable
data object CharacterListRoute

@Serializable
internal data class CharacterDetailRoute(val characterId: Int)

fun NavGraphBuilder.charactersScreens(navController: NavController, onAboutClick: () -> Unit) {
    composable<CharacterListRoute> {
        val viewModel: CharacterViewModel = hiltViewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val query by viewModel.query.collectAsStateWithLifecycle()
        val aiState by viewModel.aiState.collectAsStateWithLifecycle()
        CharacterListScreen(
            uiState = uiState,
            query = query,
            aiState = aiState,
            onQueryChange = viewModel::onQueryChange,
            onSearch = viewModel::onSearch,
            onFilterChange = viewModel::onFilterChange,
            onDownloadAi = viewModel::onDownloadAi,
            onCharacterClick = { id ->
                navController.navigate(CharacterDetailRoute(id)) { launchSingleTop = true }
            },
            onAboutClick = dropUnlessResumed { onAboutClick() },
            onRetry = viewModel::refresh
        )
    }
    composable<CharacterDetailRoute> {
        val viewModel: CharacterDetailViewModel = hiltViewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        CharacterDetailScreen(
            uiState = uiState,
            onBackClick = dropUnlessResumed { navController.popBackStack() }
        )
    }
}
