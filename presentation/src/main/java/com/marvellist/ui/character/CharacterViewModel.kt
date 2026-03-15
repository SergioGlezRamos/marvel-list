package com.marvellist.ui.character

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marvellist.domain.model.CharacterModel
import com.marvellist.domain.usecase.GetCharacterListUseCase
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
class CharacterViewModel @Inject constructor(
    private val getCharacterListUseCase: GetCharacterListUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<CharacterModel>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<CharacterModel>>> = _uiState.asStateFlow()

    init {
        loadCharacterList()
    }

    fun loadCharacterList() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = try {
                UiState.Success(getCharacterListUseCase.execute(Unit))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(e.toErrorMessage())
            }
        }
    }
}
