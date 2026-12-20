package com.marvellist.feature.characters.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.usecase.ObserveCharacterUseCase
import com.marvellist.core.ui.common.UiState
import com.marvellist.feature.characters.R
import com.marvellist.feature.characters.navigation.CharacterDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class CharacterDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeCharacter: ObserveCharacterUseCase
) : ViewModel() {

    private val characterId = savedStateHandle.toRoute<CharacterDetailRoute>().characterId

    val uiState: StateFlow<UiState<CharacterModel>> = observeCharacter(characterId)
        .map { character ->
            if (character != null) {
                UiState.Success(character)
            } else {
                UiState.Error(R.string.character_detail_not_found)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)
}
