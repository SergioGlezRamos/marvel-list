package com.marvellist.feature.characters.list

import androidx.lifecycle.SavedStateHandle
import com.marvellist.core.domain.exception.NoInternetException
import com.marvellist.core.domain.exception.TimeoutException
import com.marvellist.core.domain.model.Alignment
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.PowerStat
import com.marvellist.core.domain.model.SearchResult
import com.marvellist.core.domain.search.AiInterpreter
import com.marvellist.core.domain.search.AiStatus
import com.marvellist.core.domain.search.Interpretation
import com.marvellist.core.domain.search.InterpreterSource
import com.marvellist.core.domain.search.KeywordInterpreter
import com.marvellist.core.domain.usecase.InterpretPhraseUseCase
import com.marvellist.core.domain.usecase.ObserveCharactersUseCase
import com.marvellist.core.domain.usecase.RefreshCharactersUseCase
import com.marvellist.core.domain.usecase.SearchCharactersUseCase
import com.marvellist.core.ui.common.UiState
import com.marvellist.core.ui.common.previewCharacter
import com.marvellist.feature.characters.FakeAiInterpreter
import com.marvellist.feature.characters.FakeCharacterRepository
import com.marvellist.feature.characters.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import com.marvellist.core.ui.R as CoreUiR

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val hulk = previewCharacter.copy(id = 1, name = "Hulk")
    private val thor = previewCharacter.copy(id = 2, name = "Thor")

    @Test
    fun `shows loading and then the characters`() = runTest {
        val repository = FakeCharacterRepository().apply {
            remoteCharacters = listOf(hulk, thor)
            refreshGate = CompletableDeferred()
        }
        val viewModel = createViewModel(repository)

        assertEquals(UiState.Loading, viewModel.uiState.value)

        repository.refreshGate?.complete(Unit)

        assertEquals(UiState.Success(SearchResult(listOf(hulk, thor))), viewModel.uiState.value)
    }

    @Test
    fun `shows an error when there is nothing saved and the refresh fails`() = runTest {
        val repository = FakeCharacterRepository().apply { refreshError = NoInternetException() }

        val viewModel = createViewModel(repository)

        assertEquals(UiState.Error(CoreUiR.string.error_no_internet), viewModel.uiState.value)
    }

    @Test
    fun `keeps showing the saved characters when the refresh fails`() = runTest {
        val repository = FakeCharacterRepository(saved = listOf(hulk)).apply {
            refreshError = TimeoutException()
        }

        val viewModel = createViewModel(repository)

        assertEquals(UiState.Success(SearchResult(listOf(hulk))), viewModel.uiState.value)
    }

    @Test
    fun `loads the characters when retrying after an error`() = runTest {
        val repository = FakeCharacterRepository().apply { refreshError = NoInternetException() }
        val viewModel = createViewModel(repository)

        repository.refreshError = null
        repository.remoteCharacters = listOf(thor)
        viewModel.refresh()

        assertEquals(UiState.Success(SearchResult(listOf(thor))), viewModel.uiState.value)
    }

    @Test
    fun `filters the characters with the query`() = runTest {
        val repository = FakeCharacterRepository().apply { remoteCharacters = listOf(hulk, thor) }
        val viewModel = createViewModel(repository)

        viewModel.onQueryChange("  tho ")
        assertEquals(UiState.Success(SearchResult(listOf(thor))), viewModel.uiState.value)

        viewModel.onQueryChange("nobody")
        assertEquals(UiState.Success(SearchResult(emptyList())), viewModel.uiState.value)
    }

    @Test
    fun `restores the query from the saved state`() = runTest {
        val repository = FakeCharacterRepository().apply { remoteCharacters = listOf(hulk, thor) }

        val viewModel = createViewModel(repository, SavedStateHandle(mapOf("query" to "hulk")))

        assertEquals("hulk", viewModel.query.value)
        assertEquals(UiState.Success(SearchResult(listOf(hulk))), viewModel.uiState.value)
    }

    @Test
    fun `shows the filter it understood and lets remove a part of it`() = runTest {
        val thanos = previewCharacter.copy(
            id = 3,
            name = "Thanos",
            powerStats = previewCharacter.powerStats.copy(strength = 100),
            biography = previewCharacter.biography.copy(alignment = "bad")
        )
        val strongHulk = hulk.copy(powerStats = hulk.powerStats.copy(strength = 100))
        val repository = FakeCharacterRepository().apply { remoteCharacters = listOf(strongHulk, thanos, thor) }
        val viewModel = createViewModel(repository)
        val filter = CharacterFilter(alignment = Alignment.BAD, highStats = setOf(PowerStat.STRENGTH))

        viewModel.onQueryChange("strong villains")
        assertEquals(UiState.Success(SearchResult(listOf(thanos), byKeywords(filter))), viewModel.uiState.value)

        val onlyStrong = filter.copy(alignment = null)
        viewModel.onFilterChange(onlyStrong)
        assertEquals(
            UiState.Success(SearchResult(listOf(strongHulk, thanos), byKeywords(onlyStrong))),
            viewModel.uiState.value
        )

        viewModel.onQueryChange("thor")
        assertEquals(UiState.Success(SearchResult(listOf(thor))), viewModel.uiState.value)
    }

    @Test
    fun `asks the AI only when the search button is pressed`() = runTest {
        val repository = FakeCharacterRepository().apply { remoteCharacters = listOf(hulk, thor) }
        val filter = CharacterFilter(affiliation = "Avengers")
        val viewModel = createViewModel(repository, aiInterpreter = FakeAiInterpreter(AiStatus.READY, filter))

        viewModel.onQueryChange("the ones that saved the world")
        assertEquals(UiState.Success(SearchResult(emptyList())), viewModel.uiState.value)

        viewModel.onSearch()
        val expected = SearchResult(listOf(hulk, thor), Interpretation(filter, InterpreterSource.GEMINI_NANO))
        assertEquals(UiState.Success(expected), viewModel.uiState.value)
    }

    @Test
    fun `does not ask the AI about a name`() = runTest {
        val repository = FakeCharacterRepository().apply { remoteCharacters = listOf(hulk, thor) }
        val aiInterpreter = FakeAiInterpreter(AiStatus.READY, CharacterFilter(affiliation = "Avengers"))
        val viewModel = createViewModel(repository, aiInterpreter = aiInterpreter)

        viewModel.onQueryChange("thor")
        viewModel.onSearch()

        assertEquals(UiState.Success(SearchResult(listOf(thor))), viewModel.uiState.value)
    }

    @Test
    fun `the AI is ready after downloading it`() = runTest {
        val viewModel = createViewModel(
            FakeCharacterRepository(),
            aiInterpreter = FakeAiInterpreter(AiStatus.DOWNLOADABLE)
        )
        assertEquals(AiState(AiStatus.DOWNLOADABLE), viewModel.aiState.value)

        viewModel.onDownloadAi()

        assertEquals(AiState(AiStatus.READY), viewModel.aiState.value)
    }

    private fun byKeywords(filter: CharacterFilter) = Interpretation(filter, InterpreterSource.KEYWORDS)

    private fun TestScope.createViewModel(
        repository: FakeCharacterRepository,
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
        aiInterpreter: AiInterpreter = FakeAiInterpreter()
    ): CharacterViewModel {
        val viewModel = CharacterViewModel(
            savedStateHandle,
            SearchCharactersUseCase(ObserveCharactersUseCase(repository), KeywordInterpreter()),
            RefreshCharactersUseCase(repository),
            InterpretPhraseUseCase(aiInterpreter, KeywordInterpreter()),
            aiInterpreter
        )
        // uiState only works while someone is collecting it
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        return viewModel
    }
}
