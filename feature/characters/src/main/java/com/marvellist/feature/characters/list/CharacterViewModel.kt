package com.marvellist.feature.characters.list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.usecase.ObserveCharactersUseCase
import com.marvellist.core.domain.usecase.RefreshCharactersUseCase
import com.marvellist.core.ui.common.UiState
import com.marvellist.core.ui.common.toErrorMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
    observeCharacters: ObserveCharactersUseCase,
    private val refreshCharacters: RefreshCharactersUseCase
) : ViewModel() {

    private val refreshState = MutableStateFlow<RefreshState>(RefreshState.Loading)

    val query: StateFlow<String> = savedStateHandle.getStateFlow(QUERY_KEY, "")

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<UiState<List<CharacterModel>>> =
        combine(
            query.flatMapLatest { observeCharacters(CharacterFilter(name = it)) },
            refreshState
        ) { characters, refresh ->
            when {
                characters.isNotEmpty() || query.value.isNotBlank() -> UiState.Success(characters)
                refresh is RefreshState.Done -> UiState.Success(characters)
                refresh is RefreshState.Failed -> UiState.Error(refresh.message)
                else -> UiState.Loading
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    init {
        refresh()
    }

    fun onQueryChange(query: String) {
        savedStateHandle[QUERY_KEY] = query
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
