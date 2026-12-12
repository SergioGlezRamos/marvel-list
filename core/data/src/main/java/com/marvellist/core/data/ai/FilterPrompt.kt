package com.marvellist.core.data.ai

import com.marvellist.core.domain.model.PowerStat
import com.marvellist.core.domain.search.KnownTeams

/** Instructions shared by all the models. The examples matter more than the rules for the small ones */
internal val FILTER_INSTRUCTIONS = """
    You turn a search about comic characters into JSON. The search can be in English, Spanish or French.
    - side: "good" for heroes, "bad" for villains, "neutral", or null
    - high: stats that must be high
    - low: stats that must be low
    - team: one of the teams, or null
    Stats: ${PowerStat.entries.joinToString { it.name.lowercase() }}
    Teams: ${KnownTeams.joinToString()}
    Only use what the search says. Answer only with the JSON.

    Search: tough heroes
    {"side":"good","high":["durability"],"low":[],"team":null}
    Search: Vengadores que piensan mucho
    {"side":null,"high":["intelligence"],"low":[],"team":"Avengers"}
    Search: des méchants qui ne sont pas rapides
    {"side":"bad","high":[],"low":["speed"],"team":null}
    Search: warriors who hit hard
    {"side":null,"high":["combat","strength"],"low":[],"team":null}
    Search: X-Men
    {"side":null,"high":[],"low":[],"team":"X-Men"}
""".trimIndent()

internal fun searchPrompt(text: String): String = "Search: ${text.trim().take(MAX_SEARCH_LENGTH)}"

private const val MAX_SEARCH_LENGTH = 200
