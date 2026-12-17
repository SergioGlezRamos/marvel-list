package com.marvellist.feature.characters.list

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.marvellist.core.domain.model.Alignment
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.SearchResult
import com.marvellist.core.domain.search.AiStatus
import com.marvellist.core.domain.search.Interpretation
import com.marvellist.core.domain.search.InterpreterSource
import com.marvellist.core.ui.common.UiState
import com.marvellist.core.ui.common.previewCharacter
import com.marvellist.core.ui.theme.MarvelListTheme
import com.marvellist.feature.characters.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.marvellist.core.ui.R as CoreUiR

class CharacterListScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val queries = mutableListOf<String>()
    private var clickedId: Int? = null
    private var hasRetried = false
    private var hasDownloadedAi = false
    private var changedFilter: CharacterFilter? = null

    @Test
    fun opensTheCharacterThatIsClicked() {
        setContent(UiState.Success(SearchResult(listOf(previewCharacter.copy(id = 7, name = "Thor")))))

        composeRule.onNodeWithText("Thor").performClick()

        assertEquals(7, clickedId)
    }

    @Test
    fun showsTheErrorAndRetries() {
        setContent(UiState.Error(CoreUiR.string.error_no_internet))

        composeRule.onNodeWithText(string(CoreUiR.string.error_no_internet)).assertIsDisplayed()
        composeRule.onNodeWithText(string(CoreUiR.string.error_retry)).performClick()

        assertTrue(hasRetried)
    }

    @Test
    fun showsAMessageWhenThereAreNoResults() {
        setContent(UiState.Success(SearchResult(emptyList())))

        composeRule.onNodeWithText(string(R.string.character_list_no_results)).assertIsDisplayed()
    }

    @Test
    fun sendsTheQueryAndClearsItWhenClosingTheSearch() {
        setContent(UiState.Success(SearchResult(listOf(previewCharacter))))

        composeRule.onNodeWithContentDescription(string(R.string.character_list_search)).performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("thor")
        composeRule.onNodeWithContentDescription(string(R.string.character_list_close_search)).performClick()

        assertEquals(listOf("thor", ""), queries)
        composeRule.onNodeWithText(string(R.string.character_list_title)).assertIsDisplayed()
    }

    @Test
    fun removesTheFilterOfTheChipThatIsClicked() {
        val filter = CharacterFilter(alignment = Alignment.BAD, affiliation = "Avengers")
        setContent(UiState.Success(SearchResult(emptyList(), Interpretation(filter, InterpreterSource.KEYWORDS))))

        composeRule.onNodeWithText("Avengers").performClick()

        assertEquals(CharacterFilter(alignment = Alignment.BAD), changedFilter)
    }

    @Test
    fun offersTheAiWhenThePhoneCanDownloadIt() {
        setContent(
            uiState = UiState.Success(SearchResult(emptyList())),
            query = "who saved the world",
            aiState = AiState(AiStatus.DOWNLOADABLE)
        )

        composeRule.onNodeWithText(string(R.string.character_list_ai_download)).performClick()

        assertTrue(hasDownloadedAi)
    }

    private fun setContent(uiState: UiState<SearchResult>, query: String = "", aiState: AiState = AiState()) {
        composeRule.setContent {
            MarvelListTheme {
                CharacterListScreen(
                    uiState = uiState,
                    query = query,
                    aiState = aiState,
                    onQueryChange = { queries += it },
                    onSearch = {},
                    onFilterChange = { changedFilter = it },
                    onDownloadAi = { hasDownloadedAi = true },
                    onCharacterClick = { clickedId = it },
                    onAboutClick = {},
                    onRetry = { hasRetried = true }
                )
            }
        }
    }

    private fun string(id: Int): String = composeRule.activity.getString(id)
}
