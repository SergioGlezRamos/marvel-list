package com.marvellist.core.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.marvellist.core.data.local.model.BiographyEntity
import com.marvellist.core.data.local.model.CharacterEntity
import com.marvellist.core.data.local.model.PowerStatsEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CharacterDaoTest {

    private lateinit var database: MarvelDatabase
    private lateinit var dao: CharacterDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, MarvelDatabase::class.java).build()
        dao = database.characterDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun returnsCharactersSortedByName() = runTest {
        dao.insertAll(listOf(character(1, "Thor"), character(2, "Hulk")))

        assertEquals(listOf("Hulk", "Thor"), dao.observeCharacters("").first().map { it.name })
    }

    @Test
    fun replaceAllRemovesThePreviousCharacters() = runTest {
        dao.insertAll(listOf(character(1, "Thor")))

        dao.replaceAll(listOf(character(2, "Hulk")))

        assertEquals(listOf("Hulk"), dao.observeCharacters("").first().map { it.name })
    }

    @Test
    fun searchIgnoresCaseAndTreatsWildcardsAsText() = runTest {
        dao.insertAll(listOf(character(1, "Iron Man"), character(2, "Thor")))

        assertEquals(listOf("Iron Man"), dao.observeCharacters("MAN").first().map { it.name })
        assertEquals(emptyList<CharacterEntity>(), dao.observeCharacters("%").first())
    }

    @Test
    fun returnsTheCharacterWithAllItsFields() = runTest {
        val thor = character(1, "Thor")
        dao.insertAll(listOf(thor))

        assertEquals(thor, dao.observeCharacter(1).first())
        assertNull(dao.observeCharacter(2).first())
    }

    private fun character(id: Int, name: String) = CharacterEntity(
        id = id,
        name = name,
        imageUrl = null,
        powerStats = PowerStatsEntity(1, 2, 3, 4, 5, 6),
        biography = BiographyEntity(null, listOf("First", "Second, with comma"), null, null, "good"),
        affiliations = "Avengers"
    )
}
