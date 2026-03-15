package com.marvellist.ui.characterdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marvellist.domain.model.CharacterModel
import com.marvellist.domain.usecase.GetCharacterByIdUseCase
import com.marvellist.ui.common.UiState
import com.marvellist.ui.common.toErrorMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCharacterByIdUseCase: GetCharacterByIdUseCase
) : ViewModel() {

    private val characterId = CharacterDetailFragmentArgs.fromSavedStateHandle(savedStateHandle).characterId

    private val _uiState = MutableStateFlow<UiState<CharacterModel>>(UiState.Loading)
    val uiState: StateFlow<UiState<CharacterModel>> = _uiState.asStateFlow()

    init {
        loadCharacter()
    }

    fun loadCharacter() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = try {
                UiState.Success(getCharacterByIdUseCase.execute(characterId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(e.toErrorMessage())
            }
        }
    }
}
