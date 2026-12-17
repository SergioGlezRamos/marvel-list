package com.marvellist.core.domain.search

import com.marvellist.core.domain.model.Alignment
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.PowerStat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class KeywordInterpreterTest {

    private val interpreter = KeywordInterpreter()

    @Test
    fun `understands the same phrase in the three languages`() {
        val expected = CharacterFilter(alignment = Alignment.BAD, highStats = setOf(PowerStat.STRENGTH))

        assertEquals(expected, interpreter.interpret("strong villains"))
        assertEquals(expected, interpreter.interpret("villanos fuertes"))
        assertEquals(expected, interpreter.interpret("des méchants très forts"))
    }

    @Test
    fun `recognizes the teams by their translated name`() {
        val expected = CharacterFilter(affiliation = "Avengers", highStats = setOf(PowerStat.SPEED))

        assertEquals(expected, interpreter.interpret("fast Avengers"))
        assertEquals(expected, interpreter.interpret("Los Vengadores más rápidos"))
        assertEquals(expected, interpreter.interpret("les Vengeurs les plus rapides"))
    }

    @Test
    fun `does not read the words of a team name as filters`() {
        assertEquals(CharacterFilter(affiliation = "New Warriors"), interpreter.interpret("New Warriors"))
        assertEquals(CharacterFilter(affiliation = "Masters of Evil"), interpreter.interpret("masters of evil"))
    }

    @Test
    fun `negations look for the opposite`() {
        val weak = CharacterFilter(alignment = Alignment.BAD, lowStats = setOf(PowerStat.STRENGTH))

        assertEquals(weak, interpreter.interpret("villains who are not very strong"))
        assertEquals(weak, interpreter.interpret("villanos que no sean muy fuertes"))
        assertEquals(weak, interpreter.interpret("des méchants pas très forts"))
    }

    @Test
    fun `a negation only affects the next word`() {
        val expected = CharacterFilter(alignment = Alignment.GOOD, highStats = setOf(PowerStat.INTELLIGENCE))

        assertEquals(expected, interpreter.interpret("no malos inteligentes"))
    }

    @Test
    fun `returns null when it does not recognize anything`() {
        assertNull(interpreter.interpret("Spider-Man"))
        assertNull(interpreter.interpret("   "))
    }
}
