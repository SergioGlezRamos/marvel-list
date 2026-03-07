package com.marvellist.data.repository

import com.marvellist.data.net.SuperheroApi
import com.marvellist.data.net.model.toDomainModel
import com.marvellist.domain.model.CharacterModel
import com.marvellist.domain.repository.CharacterRepository
import javax.inject.Inject

private const val MARVEL_PUBLISHER = "Marvel Comics"

class ApiCharacterRepository @Inject constructor(
    private val superheroApi: SuperheroApi
) : CharacterRepository {

    override suspend fun getCharacterList(): List<CharacterModel> {
        return superheroApi.getCharacterList()
            .filter { it.biography.publisher == MARVEL_PUBLISHER }
            .map { it.toDomainModel() }
            .sortedBy { it.name }
    }

    override suspend fun getCharacterById(id: Int): CharacterModel {
        return superheroApi.getCharacterById(id).toDomainModel()
    }
}
