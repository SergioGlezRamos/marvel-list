package com.marvellist.core.domain.search

import com.marvellist.core.domain.model.Alignment
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.PowerStat
import com.marvellist.core.domain.text.toPlainWords
import javax.inject.Inject

// Enough for "not very strong" or "que no son fuertes"
private const val NEGATION_DISTANCE = 2

// Longer names go first, so "New Warriors" is not read as someone good at fighting
private val TeamNames: List<Pair<String, String>> =
    Teams.flatMap { (team, names) -> names.map { it to team } }.sortedByDescending { (name, _) -> name.length }

/** Turns a phrase into a filter by looking for known words. It works offline and on any phone */
class KeywordInterpreter @Inject constructor() {

    /** Returns null when it does not recognize anything */
    fun interpret(text: String): CharacterFilter? {
        val phrase = " ${text.toPlainWords()} "
        val team = TeamNames.firstOrNull { (name, _) -> " $name " in phrase }
        val words = (team?.let { (name, _) -> phrase.replace(" $name ", " ") } ?: phrase).trim().split(" ")

        var alignment: Alignment? = null
        val highStats = mutableSetOf<PowerStat>()
        val lowStats = mutableSetOf<PowerStat>()
        var lastMatch = -1

        words.forEachIndexed { index, word ->
            val start = maxOf(lastMatch + 1, index - NEGATION_DISTANCE)
            val isNegative = words.subList(minOf(start, index), index).any { it in NegativeWords }
            val side = AlignmentWords[word]
            val high = HighStatWords[word]
            val low = LowStatWords[word]
            when {
                side != null -> alignment = if (isNegative) side.opposite() else side
                high != null -> (if (isNegative) lowStats else highStats) += high
                low != null -> (if (isNegative) highStats else lowStats) += low
            }
            if (side != null || high != null || low != null) lastMatch = index
        }

        return CharacterFilter(
            alignment = alignment,
            highStats = highStats - lowStats,
            lowStats = lowStats,
            affiliation = team?.second
        ).takeUnless { it.isEmpty }
    }

    private fun Alignment.opposite(): Alignment? = when (this) {
        Alignment.GOOD -> Alignment.BAD
        Alignment.BAD -> Alignment.GOOD
        Alignment.NEUTRAL -> null
    }
}
