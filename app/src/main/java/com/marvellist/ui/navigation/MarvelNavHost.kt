package com.marvellist.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.marvellist.feature.about.navigation.AboutRoute
import com.marvellist.feature.about.navigation.aboutScreen
import com.marvellist.feature.characters.navigation.CharacterListRoute
import com.marvellist.feature.characters.navigation.charactersScreens

/** The features do not know each other, so they are connected here */
@Composable
fun MarvelNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = CharacterListRoute) {
        charactersScreens(
            navController = navController,
            onAboutClick = { navController.navigate(AboutRoute) }
        )
        aboutScreen(navController)
    }
}
