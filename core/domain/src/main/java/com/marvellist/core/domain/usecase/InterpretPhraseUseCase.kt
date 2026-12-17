package com.marvellist.core.domain.usecase

import com.marvellist.core.domain.search.AiInterpreter
import com.marvellist.core.domain.search.AiStatus
import com.marvellist.core.domain.search.Interpretation
import com.marvellist.core.domain.search.InterpreterSource
import com.marvellist.core.domain.search.KeywordInterpreter
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val AiTimeout = 8.seconds

/**
 * Chooses who reads the phrase. Gemini Nano goes first when the phone has it. The keywords are used when it
 * is not there, does not understand the phrase or takes too long.
 */
class InterpretPhraseUseCase @Inject constructor(
    private val aiInterpreter: AiInterpreter,
    private val keywordInterpreter: KeywordInterpreter
) {
    suspend operator fun invoke(text: String): Interpretation? {
        val aiFilter = withTimeoutOrNull(AiTimeout) {
            if (aiInterpreter.getStatus() == AiStatus.READY) aiInterpreter.interpret(text) else null
        }
        return if (aiFilter != null) {
            Interpretation(aiFilter, InterpreterSource.GEMINI_NANO)
        } else {
            keywordInterpreter.interpret(text)?.let { Interpretation(it, InterpreterSource.KEYWORDS) }
        }
    }
}
