package com.marvellist.domain.repository

import com.marvellist.domain.model.CharacterModel

interface CharacterRepository {
    suspend fun getCharacterList(): List<CharacterModel>

    suspend fun getCharacterById(id: Int): CharacterModel
}
