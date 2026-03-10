package com.marvellist.ui.character

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.marvellist.base.BaseViewModel
import com.marvellist.domain.model.CharacterModel
import com.marvellist.domain.usecase.GetCharacterListUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CharacterViewModel @Inject constructor(
    private val getCharacterListUseCase: GetCharacterListUseCase
) : BaseViewModel() {

    val characterList = MutableLiveData<List<CharacterModel>>()

    val loadingState = MutableLiveData<Boolean>()

    fun loadCharacterList() {
        if (characterList.value != null) return

        executeUseCaseWithException(
            {
                loadingState.value = true
                characterList.value = getCharacterListUseCase.execute(Unit)
                loadingState.value = false
            },
            { error ->
                loadingState.value = false
                Log.d("Exception", error.message.orEmpty())
            }
        )
    }
}
