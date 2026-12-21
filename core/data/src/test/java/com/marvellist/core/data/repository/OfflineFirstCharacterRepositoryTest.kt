package com.marvellist.core.data.repository

import com.marvellist.core.data.characterApiModel
import com.marvellist.core.data.local.CharacterDao
import com.marvellist.core.data.local.model.CharacterEntity
import com.marvellist.core.data.net.SuperheroApi
import com.marvellist.core.data.net.model.CharacterApiModel
import com.marvellist.core.data.net.model.toDomainModel
import com.marvellist.core.domain.exception.NoInternetException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineFirstCharacterRepositoryTest {

    private val api = FakeSuperheroApi()
    private val repository = OfflineFirstCharacterRepository(api, FakeCharacterDao())

    @Test
    fun `refresh saves only the characters published by Marvel`() = runTest {
        api.characters = listOf(
            characterApiModel(id = 1, name = "Hulk"),
            characterApiModel(id = 2, name = "Batman", publisher = "DC Comics"),
            characterApiModel(id = 3, name = "Unknown", publisher = null)
        )

        repository.refreshCharacters()

        assertEquals(listOf("Hulk"), repository.observeCharacters().first().map { it.name })
    }

    @Test
    fun `refresh saves the Marvel characters that have an alias as publisher`() = runTest {
        api.characters = listOf(
            characterApiModel(id = 1, name = "Thor", publisher = "Rune King Thor"),
            characterApiModel(id = 2, name = "Robin", publisher = "Batman II")
        )

        repository.refreshCharacters()

        assertEquals(listOf("Thor"), repository.observeCharacters().first().map { it.name })
    }

    @Test
    fun `keeps the saved characters when the refresh fails`() = runTest {
        api.characters = listOf(characterApiModel(name = "Hulk"))
        repository.refreshCharacters()
        api.error = NoInternetException()

        val result = runCatching { repository.refreshCharacters() }

        assertTrue(result.exceptionOrNull() is NoInternetException)
        assertEquals(listOf("Hulk"), repository.observeCharacters().first().map { it.name })
    }

    @Test
    fun `searches the saved characters by name`() = runTest {
        api.characters = listOf(
            characterApiModel(id = 1, name = "Iron Man"),
            characterApiModel(id = 2, name = "Thor")
        )
        repository.refreshCharacters()

        assertEquals(listOf("Iron Man"), repository.observeCharacters("iron").first().map { it.name })
    }

    @Test
    fun `returns the saved character with all its fields`() = runTest {
        val thor = characterApiModel(id = 7, name = "Thor")
        api.characters = listOf(thor)
        repository.refreshCharacters()

        assertEquals(thor.toDomainModel(), repository.observeCharacter(7).first())
    }
}

private class FakeSuperheroApi : SuperheroApi {
    var characters: List<CharacterApiModel> = emptyList()
    var error: Exception? = null

    override suspend fun getCharacterList(): List<CharacterApiModel> {
        error?.let { throw it }
        return characters
    }
}

private class FakeCharacterDao : CharacterDao {
    private val characters = MutableStateFlow<List<CharacterEntity>>(emptyList())

    override fun observeCharacters(query: String): Flow<List<CharacterEntity>> =
        characters.map { list -> list.filter { it.name.contains(query, ignoreCase = true) } }

    override fun observeCharacter(id: Int): Flow<CharacterEntity?> =
        characters.map { list -> list.find { it.id == id } }

    override suspend fun insertAll(characters: List<CharacterEntity>) {
        this.characters.update { it + characters }
    }

    override suspend fun deleteAll() {
        characters.value = emptyList()
    }
}
