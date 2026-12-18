package com.marvellist.core.data.ai

import com.marvellist.core.domain.model.Alignment
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.PowerStat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FilterResponseParserTest {

    private val parser = FilterResponseParser()

    @Test
    fun `reads the filter even with text around it`() {
        val response = """
            <think></think>Here it is:
            ```json
            {"side":"bad","high":["strength"],"low":["speed"],"team":"x-men"}
            ```
        """.trimIndent()

        val expected = CharacterFilter(
            alignment = Alignment.BAD,
            highStats = setOf(PowerStat.STRENGTH),
            lowStats = setOf(PowerStat.SPEED),
            affiliation = "X-Men"
        )
        assertEquals(expected, parser.parse(response))
    }

    @Test
    fun `discards the values that do not exist`() {
        val response = """{"side":"evil","high":["charisma","combat"],"low":null,"team":"Justice League"}"""

        assertEquals(CharacterFilter(highStats = setOf(PowerStat.COMBAT)), parser.parse(response))
    }

    @Test
    fun `returns null when there is nothing to use`() {
        assertNull(parser.parse("I do not know"))
        assertNull(parser.parse("{not json}"))
        assertNull(parser.parse("""{"side":null,"high":[],"low":[],"team":null}"""))
    }
}
