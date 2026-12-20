package com.marvellist.core.domain.repository

import com.marvellist.core.domain.model.CharacterModel
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun observeCharacters(query: String = ""): Flow<List<CharacterModel>>

    fun observeCharacter(id: Int): Flow<CharacterModel?>

    suspend fun refreshCharacters()
}
