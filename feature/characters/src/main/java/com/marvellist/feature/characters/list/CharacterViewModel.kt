package com.marvellist.feature.characters.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.SearchResult
import com.marvellist.core.domain.usecase.RefreshCharactersUseCase
import com.marvellist.core.domain.usecase.SearchCharactersUseCase
import com.marvellist.core.ui.common.UiState
import com.marvellist.core.ui.common.toErrorMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val QUERY_KEY = "query"

@HiltViewModel
internal class CharacterViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    searchCharacters: SearchCharactersUseCase,
    private val refreshCharacters: RefreshCharactersUseCase
) : ViewModel() {

    private val refreshState = MutableStateFlow<RefreshState>(RefreshState.Loading)

    val query: StateFlow<String> = savedStateHandle.getStateFlow(QUERY_KEY, "")

    // Set when the user removes one of the filters that were understood from the text
    private val editedFilter = MutableStateFlow<CharacterFilter?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val searchResult: Flow<SearchResult> =
        combine(query, editedFilter, ::Pair).flatMapLatest { (query, filter) ->
            if (filter != null) searchCharacters(filter) else searchCharacters(query)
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
    }

    fun onQueryChange(query: String) {
        editedFilter.value = null
        savedStateHandle[QUERY_KEY] = query
    }

    fun onFilterChange(filter: CharacterFilter) {
        editedFilter.value = filter
    }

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
