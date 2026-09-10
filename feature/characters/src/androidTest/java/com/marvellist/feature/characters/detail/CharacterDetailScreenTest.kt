package com.marvellist.feature.characters.detail

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.ui.common.UiState
import com.marvellist.core.ui.common.previewCharacter
import com.marvellist.core.ui.theme.MarvelListTheme
import com.marvellist.feature.characters.R
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.marvellist.core.ui.R as CoreUiR

class CharacterDetailScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private var hasGoneBack = false

    @Test
    fun showsTheStatsAndTheBiography() {
        setContent(UiState.Success(previewCharacter.copy(affiliations = null)))

        composeRule.onNodeWithText("Spider-Man").assertIsDisplayed()
        composeRule.onNodeWithText("90").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.character_detail_full_name, "Peter Parker"))
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.character_detail_affiliations_title)).assertDoesNotExist()
    }

    @Test
    fun goesBackFromTheTopBar() {
        setContent(UiState.Error(R.string.character_detail_not_found))

        composeRule.onNodeWithText(string(R.string.character_detail_not_found)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(string(CoreUiR.string.navigate_up)).performClick()

        assertTrue(hasGoneBack)
    }

    private fun setContent(uiState: UiState<CharacterModel>) {
        composeRule.setContent {
            MarvelListTheme {
                CharacterDetailScreen(uiState = uiState, onBackClick = { hasGoneBack = true })
            }
        }
    }

    private fun string(id: Int, vararg args: Any): String = composeRule.activity.getString(id, *args)
}
