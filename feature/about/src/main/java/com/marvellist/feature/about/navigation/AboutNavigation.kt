package com.marvellist.feature.about.navigation

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.marvellist.feature.about.AboutScreen
import kotlinx.serialization.Serializable

@Serializable
data object AboutRoute

fun NavGraphBuilder.aboutScreen(navController: NavController) {
    composable<AboutRoute> {
        AboutScreen(onBackClick = dropUnlessResumed { navController.popBackStack() })
    }
}
