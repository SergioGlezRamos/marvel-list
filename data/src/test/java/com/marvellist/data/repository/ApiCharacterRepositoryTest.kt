package com.marvellist.data.repository

import com.marvellist.data.characterApiModel
import com.marvellist.data.net.SuperheroApi
import com.marvellist.data.net.model.CharacterApiModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ApiCharacterRepositoryTest {

    @Test
    fun `returns only the characters published by Marvel`() = runTest {
        val repository = repositoryWith(
            characterApiModel(id = 1, name = "Hulk"),
            characterApiModel(id = 2, name = "Batman", publisher = "DC Comics"),
            characterApiModel(id = 3, name = "Unknown", publisher = null)
        )

        assertEquals(listOf("Hulk"), repository.getCharacterList().map { it.name })
    }

    @Test
    fun `returns the characters sorted by name`() = runTest {
        val repository = repositoryWith(
            characterApiModel(id = 1, name = "Thor"),
            characterApiModel(id = 2, name = "Hulk"),
            characterApiModel(id = 3, name = "Iron Man")
        )

        assertEquals(
            listOf("Hulk", "Iron Man", "Thor"),
            repository.getCharacterList().map { it.name }
        )
    }

    @Test
    fun `returns the character with the requested id`() = runTest {
        val repository = repositoryWith(
            characterApiModel(id = 1, name = "Thor"),
            characterApiModel(id = 2, name = "Hulk")
        )

        assertEquals("Hulk", repository.getCharacterById(2).name)
    }

    private fun repositoryWith(vararg characters: CharacterApiModel) =
        ApiCharacterRepository(FakeSuperheroApi(characters.toList()))
}

private class FakeSuperheroApi(private val characters: List<CharacterApiModel>) : SuperheroApi {

    override suspend fun getCharacterList(): List<CharacterApiModel> = characters

    override suspend fun getCharacterById(id: Int): CharacterApiModel =
        characters.first { it.id == id }
}
