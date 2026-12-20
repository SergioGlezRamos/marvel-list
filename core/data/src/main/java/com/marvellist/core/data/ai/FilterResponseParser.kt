package com.marvellist.core.data.ai

import com.marvellist.core.domain.model.Alignment
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.PowerStat
import com.marvellist.core.domain.search.KnownTeams
import com.marvellist.core.domain.text.toPlainWords
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import javax.inject.Inject

/** A model can answer anything, so the values that do not exist in the app are discarded */
internal class FilterResponseParser @Inject constructor() {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun parse(response: String): CharacterFilter? = readAnswer(response)?.let { answer ->
        val lowStats = answer.low.toStats()
        CharacterFilter(
            alignment = Alignment.entries.find { it.apiValue == answer.side?.lowercase() },
            highStats = answer.high.toStats() - lowStats,
            lowStats = lowStats,
            affiliation = answer.team?.toPlainWords()?.let { team -> KnownTeams.find { it.toPlainWords() == team } }
        ).takeUnless { it.isEmpty }
    }

    // Some models write text before and after the JSON
    private fun readAnswer(response: String): FilterResponse? = try {
        val start = response.lastIndexOf('{')
        val end = response.lastIndexOf('}')
        if (start in 0..end) json.decodeFromString(response.substring(start, end + 1)) else null
    } catch (_: SerializationException) {
        null
    }

    private fun List<String>?.toStats(): Set<PowerStat> = orEmpty()
        .mapNotNull { name -> PowerStat.entries.find { it.name.equals(name, ignoreCase = true) } }
        .toSet()
}

@Serializable
private data class FilterResponse(
    val side: String? = null,
    val high: List<String>? = null,
    val low: List<String>? = null,
    val team: String? = null
)
