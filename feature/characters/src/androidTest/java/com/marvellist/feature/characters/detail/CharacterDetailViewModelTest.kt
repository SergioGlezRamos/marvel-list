package com.marvellist.feature.characters.detail

import androidx.lifecycle.SavedStateHandle
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.repository.CharacterRepository
import com.marvellist.core.domain.usecase.ObserveCharacterUseCase
import com.marvellist.core.ui.common.UiState
import com.marvellist.core.ui.common.previewCharacter
import com.marvellist.feature.characters.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

/** It runs on a device because reading the navigation arguments needs the Android framework */
class CharacterDetailViewModelTest {

    @Test
    fun showsTheCharacterOfTheRoute() {
        assertEquals(UiState.Success(previewCharacter), stateFor(characterId = previewCharacter.id))
    }

    @Test
    fun showsAnErrorWhenTheCharacterIsNotSaved() {
        assertEquals(UiState.Error(R.string.character_detail_not_found), stateFor(characterId = 99))
    }

    private fun stateFor(characterId: Int): UiState<CharacterModel> = runBlocking {
        val viewModel = CharacterDetailViewModel(
            SavedStateHandle(mapOf("characterId" to characterId)),
            ObserveCharacterUseCase(SingleCharacterRepository)
        )
        viewModel.uiState.first { it !is UiState.Loading }
    }
}

private object SingleCharacterRepository : CharacterRepository {
    override fun observeCharacters(query: String): Flow<List<CharacterModel>> = flowOf(listOf(previewCharacter))

    override fun observeCharacter(id: Int): Flow<CharacterModel?> =
        flowOf(previewCharacter.takeIf { it.id == id })

    override suspend fun refreshCharacters() = Unit
}
