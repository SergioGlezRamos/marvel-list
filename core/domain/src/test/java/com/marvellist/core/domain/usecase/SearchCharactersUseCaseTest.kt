package com.marvellist.core.domain.usecase

import com.marvellist.core.domain.model.Alignment
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.model.PowerStat
import com.marvellist.core.domain.model.SearchResult
import com.marvellist.core.domain.model.character
import com.marvellist.core.domain.repository.CharacterRepository
import com.marvellist.core.domain.search.Interpretation
import com.marvellist.core.domain.search.InterpreterSource
import com.marvellist.core.domain.search.KeywordInterpreter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchCharactersUseCaseTest {

    private val strongGuy = character("Strong Guy", strength = 90)
    private val thanos = character("Thanos", alignment = "bad", strength = 100)
    private val searchCharacters = SearchCharactersUseCase(
        ObserveCharactersUseCase(FakeCharacterRepository(listOf(strongGuy, thanos))),
        KeywordInterpreter()
    )

    @Test
    fun `a name wins over the words it contains`() = runTest {
        assertEquals(SearchResult(listOf(strongGuy)), searchCharacters(" strong ").first())
    }

    @Test
    fun `reads the text as a phrase when nobody has that name`() = runTest {
        val filter = CharacterFilter(alignment = Alignment.BAD, highStats = setOf(PowerStat.STRENGTH))

        assertEquals(
            SearchResult(listOf(thanos), Interpretation(filter, InterpreterSource.KEYWORDS)),
            searchCharacters("strong villains").first()
        )
    }

    @Test
    fun `returns nothing when the text means nothing`() = runTest {
        assertEquals(SearchResult(emptyList()), searchCharacters("nobody").first())
    }
}

private class FakeCharacterRepository(private val characters: List<CharacterModel>) : CharacterRepository {

    override fun observeCharacters(query: String): Flow<List<CharacterModel>> =
        flowOf(characters.filter { it.name.contains(query, ignoreCase = true) })

    override fun observeCharacter(id: Int): Flow<CharacterModel?> = flowOf(characters.find { it.id == id })

    override suspend fun refreshCharacters() = Unit
}
