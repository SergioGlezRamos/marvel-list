package com.marvellist.feature.characters

import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.repository.CharacterRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeCharacterRepository(
    saved: List<CharacterModel> = emptyList()
) : CharacterRepository {

    private val characters = MutableStateFlow(saved)

    var remoteCharacters: List<CharacterModel> = emptyList()
    var refreshError: Exception? = null

    /** When set, the refresh does not finish until it is completed */
    var refreshGate: CompletableDeferred<Unit>? = null

    override fun observeCharacters(query: String): Flow<List<CharacterModel>> =
        characters.map { list -> list.filter { it.name.contains(query, ignoreCase = true) } }

    override fun observeCharacter(id: Int): Flow<CharacterModel?> =
        characters.map { list -> list.find { it.id == id } }

    override suspend fun refreshCharacters() {
        refreshGate?.await()
        refreshError?.let { throw it }
        characters.value = remoteCharacters
    }
}
