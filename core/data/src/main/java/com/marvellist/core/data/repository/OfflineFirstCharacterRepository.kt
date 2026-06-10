package com.marvellist.core.data.repository

import com.marvellist.core.data.local.CharacterDao
import com.marvellist.core.data.local.model.toDomainModel
import com.marvellist.core.data.local.model.toEntity
import com.marvellist.core.data.net.SuperheroApi
import com.marvellist.core.data.net.model.toDomainModel
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private const val MARVEL_PUBLISHER = "Marvel Comics"

/**
 * The database is the only source the UI reads from. The API is just used to keep it up to date.
 */
class OfflineFirstCharacterRepository @Inject constructor(
    private val superheroApi: SuperheroApi,
    private val characterDao: CharacterDao
) : CharacterRepository {

    override fun observeCharacters(query: String): Flow<List<CharacterModel>> {
        return characterDao.observeCharacters(query).map { characters ->
            characters.map { it.toDomainModel() }
        }
    }

    override fun observeCharacter(id: Int): Flow<CharacterModel?> {
        return characterDao.observeCharacter(id).map { it?.toDomainModel() }
    }

    override suspend fun refreshCharacters() {
        val characters = superheroApi.getCharacterList()
            .filter { it.biography.publisher == MARVEL_PUBLISHER }
            .map { it.toDomainModel().toEntity() }
        characterDao.replaceAll(characters)
    }
}
