package com.marvellist.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterFilterTest {

    private val hulk = character("Hulk", strength = 100, speed = 63, affiliations = "Avengers, Defenders")
    private val thanos = character("Thanos", alignment = "bad", strength = 100, speed = 33)
    private val wasp = character("Wasp", strength = 10, affiliations = "formerly Secret Avengers")

    @Test
    fun `the empty filter matches everyone`() {
        assertTrue(listOf(hulk, thanos, wasp).all(CharacterFilter.EMPTY::matches))
    }

    @Test
    fun `all the conditions must be met`() {
        val filter = CharacterFilter(alignment = Alignment.BAD, highStats = setOf(PowerStat.STRENGTH))

        assertTrue(filter.matches(thanos))
        assertFalse(filter.matches(hulk))
    }

    @Test
    fun `low stats leave out the strong ones`() {
        val filter = CharacterFilter(lowStats = setOf(PowerStat.STRENGTH))

        assertEquals(listOf(wasp), listOf(hulk, thanos, wasp).filter(filter::matches))
    }

    @Test
    fun `finds the team between the affiliations`() {
        val filter = CharacterFilter(affiliation = "avengers")

        assertEquals(listOf(hulk, wasp), listOf(hulk, thanos, wasp).filter(filter::matches))
    }

    @Test
    fun `sorts by the requested stats`() {
        val quicksilver = character("Quicksilver", speed = 100)
        val filter = CharacterFilter(highStats = setOf(PowerStat.SPEED))

        assertEquals(listOf(quicksilver, hulk, thanos), filter.sort(listOf(hulk, thanos, quicksilver)))
    }
}
