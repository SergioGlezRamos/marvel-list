package com.marvellist.ui.characterdetail

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.marvellist.base.BaseViewModel
import com.marvellist.domain.model.CharacterModel
import com.marvellist.domain.usecase.GetCharacterByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CharacterDetailViewModel @Inject constructor(
    private val getCharacterByIdUseCase: GetCharacterByIdUseCase
) : BaseViewModel() {

    val character = MutableLiveData<CharacterModel>()

    val loadingState = MutableLiveData<Boolean>()

    fun loadCharacter(id: Int) {
        if (character.value != null) return

        executeUseCaseWithException(
            {
                loadingState.value = true
                character.value = getCharacterByIdUseCase.execute(id)
                loadingState.value = false
            },
            { error ->
                loadingState.value = false
                Log.d("Exception", error.message.orEmpty())
            }
        )
    }
}
