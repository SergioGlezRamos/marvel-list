package com.marvellist.core.domain.search

import com.marvellist.core.domain.model.CharacterFilter

enum class InterpreterSource {
    GEMINI_NANO,
    KEYWORDS
}

/** What was understood from a phrase and who understood it */
data class Interpretation(
    val filter: CharacterFilter,
    val source: InterpreterSource
)
