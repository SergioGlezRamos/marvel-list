package com.marvellist.ui.character

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marvellist.domain.model.CharacterModel
import com.marvellist.domain.usecase.ObserveCharactersUseCase
import com.marvellist.domain.usecase.RefreshCharactersUseCase
import com.marvellist.ui.common.RefreshState
import com.marvellist.ui.common.UiState
import com.marvellist.ui.common.toErrorMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterViewModel @Inject constructor(
    observeCharacters: ObserveCharactersUseCase,
    private val refreshCharacters: RefreshCharactersUseCase
) : ViewModel() {

    private val refreshState = MutableStateFlow<RefreshState>(RefreshState.Loading)

    val uiState: StateFlow<UiState<List<CharacterModel>>> =
        combine(observeCharacters(), refreshState) { characters, refresh ->
            when {
                characters.isNotEmpty() || refresh is RefreshState.Done -> UiState.Success(characters)
                refresh is RefreshState.Failed -> UiState.Error(refresh.message)
                else -> UiState.Loading
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    init {
        refresh()
    }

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
