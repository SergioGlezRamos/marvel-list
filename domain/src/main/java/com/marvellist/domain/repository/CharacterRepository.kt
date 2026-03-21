package com.marvellist.domain.repository

import com.marvellist.domain.model.CharacterModel
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun observeCharacters(): Flow<List<CharacterModel>>

    fun observeCharacter(id: Int): Flow<CharacterModel?>

    suspend fun refreshCharacters()
}
