package com.marvellist.core.domain.model

/** Side of a character. [apiValue] is how the API writes it */
enum class Alignment(val apiValue: String) {
    GOOD("good"),
    BAD("bad"),
    NEUTRAL("neutral")
}
