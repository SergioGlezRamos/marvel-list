package com.marvellist.ui.character

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.marvellist.base.BaseViewModel
import com.marvellist.domain.model.CharacterModel
import com.marvellist.domain.usecase.GetCharacterListUseCase
import org.kodein.di.Kodein
import org.kodein.di.KodeinAware
import org.kodein.di.android.closestKodein
import org.kodein.di.generic.instance

class CharacterViewModel(context: Context) : BaseViewModel(), KodeinAware {

    val characterList = MutableLiveData<List<CharacterModel>>()

    val loadingState = MutableLiveData<Boolean>()

    override val kodein: Kodein by closestKodein(context)

    private val getCharacterListUseCase: GetCharacterListUseCase by instance()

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
