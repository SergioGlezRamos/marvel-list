package com.marvellist.ui.characterdetail

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.marvellist.base.BaseViewModel
import com.marvellist.domain.model.CharacterModel
import com.marvellist.domain.usecase.GetCharacterByIdUseCase
import org.kodein.di.Kodein
import org.kodein.di.KodeinAware
import org.kodein.di.android.closestKodein
import org.kodein.di.generic.instance

class CharacterDetailViewModel(context: Context) : BaseViewModel(), KodeinAware {

    val character = MutableLiveData<CharacterModel>()

    val loadingState = MutableLiveData<Boolean>()

    override val kodein: Kodein by closestKodein(context)

    private val getCharacterByIdUseCase: GetCharacterByIdUseCase by instance()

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
