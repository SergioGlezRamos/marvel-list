package com.marvellist.feature.characters.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.SearchResult
import com.marvellist.core.domain.search.AiInterpreter
import com.marvellist.core.domain.search.AiStatus
import com.marvellist.core.domain.search.Interpretation
import com.marvellist.core.domain.search.InterpreterSource
import com.marvellist.core.domain.usecase.InterpretPhraseUseCase
import com.marvellist.core.domain.usecase.RefreshCharactersUseCase
import com.marvellist.core.domain.usecase.SearchCharactersUseCase
import com.marvellist.core.ui.common.UiState
import com.marvellist.core.ui.common.toErrorMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val QUERY_KEY = "query"

@HiltViewModel
internal class CharacterViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    searchCharacters: SearchCharactersUseCase,
    private val refreshCharacters: RefreshCharactersUseCase,
    private val interpretPhrase: InterpretPhraseUseCase,
    private val aiInterpreter: AiInterpreter
) : ViewModel() {

    private val refreshState = MutableStateFlow<RefreshState>(RefreshState.Loading)

    val query: StateFlow<String> = savedStateHandle.getStateFlow(QUERY_KEY, "")

    // Set when the user asks for it or removes a filter. Otherwise the text is read while typing
    private val interpretation = MutableStateFlow<Interpretation?>(null)
    private var readingJob: Job? = null

    private val _aiState = MutableStateFlow(AiState())
    val aiState: StateFlow<AiState> = _aiState.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    private val searchResult: Flow<SearchResult> =
        combine(query, interpretation, ::Pair).flatMapLatest { (query, interpretation) ->
            if (interpretation != null) searchCharacters(interpretation) else searchCharacters(query)
        }

    val uiState: StateFlow<UiState<SearchResult>> =
        combine(searchResult, refreshState) { result, refresh ->
            when {
                result.characters.isNotEmpty() || query.value.isNotBlank() -> UiState.Success(result)
                refresh is RefreshState.Done -> UiState.Success(result)
                refresh is RefreshState.Failed -> UiState.Error(refresh.message)
                else -> UiState.Loading
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    init {
        refresh()
        viewModelScope.launch { updateAiStatus() }
    }

    fun onQueryChange(query: String) {
        readingJob?.cancel()
        interpretation.value = null
        savedStateHandle[QUERY_KEY] = query
    }

    fun onFilterChange(filter: CharacterFilter) {
        val source = currentResult?.interpretation?.source ?: InterpreterSource.KEYWORDS
        interpretation.value = Interpretation(filter, source)
    }

    /** Reads the phrase with the best option of this phone. Names are already found while typing */
    fun onSearch() {
        val isName = currentResult?.run { characters.isNotEmpty() && interpretation == null } ?: true
        if (query.value.isBlank() || isName) return
        readingJob?.cancel()
        readingJob = viewModelScope.launch {
            _aiState.update { it.copy(isReading = it.status == AiStatus.READY) }
            try {
                interpretation.value = interpretPhrase(query.value)
            } finally {
                _aiState.update { it.copy(isReading = false) }
            }
        }
    }

    fun onDownloadAi() {
        _aiState.update { it.copy(status = AiStatus.DOWNLOADING) }
        viewModelScope.launch {
            aiInterpreter.download()
            updateAiStatus()
        }
    }

    private suspend fun updateAiStatus() {
        val status = aiInterpreter.getStatus()
        _aiState.update { it.copy(status = status) }
    }

    private val currentResult: SearchResult?
        get() = (uiState.value as? UiState.Success)?.data

    // Whatever goes wrong must end up as an error on the screen
    @Suppress("TooGenericExceptionCaught")
    fun refresh() {
        viewModelScope.launch {
            refreshState.value = RefreshState.Loading
            refreshState.value = try {
                refreshCharacters()
                RefreshState.Done
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                RefreshState.Failed(e.toErrorMessage())
            }
        }
    }
}
