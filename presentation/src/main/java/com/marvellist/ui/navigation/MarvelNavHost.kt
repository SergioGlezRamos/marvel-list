package com.marvellist.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.marvellist.ui.about.AboutScreen
import com.marvellist.ui.character.CharacterListScreen
import com.marvellist.ui.character.CharacterViewModel
import com.marvellist.ui.characterdetail.CharacterDetailScreen
import com.marvellist.ui.characterdetail.CharacterDetailViewModel

@Composable
fun MarvelNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = CharacterListRoute) {
        composable<CharacterListRoute> {
            val viewModel: CharacterViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val query by viewModel.query.collectAsStateWithLifecycle()
            CharacterListScreen(
                uiState = uiState,
                query = query,
                onQueryChange = viewModel::onQueryChange,
                onCharacterClick = { id ->
                    navController.navigate(CharacterDetailRoute(id)) { launchSingleTop = true }
                },
                onAboutClick = dropUnlessResumed { navController.navigate(AboutRoute) },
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
        composable<AboutRoute> {
            AboutScreen(onBackClick = dropUnlessResumed { navController.popBackStack() })
        }
    }
}
