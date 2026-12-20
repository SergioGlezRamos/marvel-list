package com.marvellist.core.domain.usecase

import com.marvellist.core.domain.model.Alignment
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.PowerStat
import com.marvellist.core.domain.search.AiInterpreter
import com.marvellist.core.domain.search.AiStatus
import com.marvellist.core.domain.search.Interpretation
import com.marvellist.core.domain.search.InterpreterSource
import com.marvellist.core.domain.search.KeywordInterpreter
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.time.Duration.Companion.minutes

class InterpretPhraseUseCaseTest {

    private val aiFilter = CharacterFilter(highStats = setOf(PowerStat.SPEED))
    private val fromAi = Interpretation(aiFilter, InterpreterSource.GEMINI_NANO)
    private val fromKeywords =
        Interpretation(CharacterFilter(alignment = Alignment.BAD), InterpreterSource.KEYWORDS)

    @Test
    fun `uses Gemini Nano when it is ready`() = runTest {
        assertEquals(fromAi, interpret(FakeAiInterpreter { aiFilter }))
    }

    @Test
    fun `uses the keywords when the phone does not have Gemini Nano`() = runTest {
        assertEquals(fromKeywords, interpret(FakeAiInterpreter(AiStatus.UNAVAILABLE) { aiFilter }))
        assertEquals(fromKeywords, interpret(FakeAiInterpreter(AiStatus.DOWNLOADABLE) { aiFilter }))
    }

    @Test
    fun `uses the keywords when Gemini Nano does not understand the phrase`() = runTest {
        assertEquals(fromKeywords, interpret(FakeAiInterpreter { null }))
    }

    @Test
    fun `uses the keywords when Gemini Nano takes too long`() = runTest {
        val slow = FakeAiInterpreter {
            delay(1.minutes)
            aiFilter
        }

        assertEquals(fromKeywords, interpret(slow))
    }

    @Test
    fun `returns null when nobody understands the phrase`() = runTest {
        assertNull(interpret(FakeAiInterpreter { null }, text = "something else"))
    }

    private suspend fun interpret(ai: AiInterpreter, text: String = "villains"): Interpretation? =
        InterpretPhraseUseCase(ai, KeywordInterpreter())(text)
}

private class FakeAiInterpreter(
    private val status: AiStatus = AiStatus.READY,
    private val answer: suspend () -> CharacterFilter?
) : AiInterpreter {

    override suspend fun getStatus(): AiStatus = status

    override suspend fun download(): Boolean = true

    override suspend fun interpret(text: String): CharacterFilter? = answer()
}
