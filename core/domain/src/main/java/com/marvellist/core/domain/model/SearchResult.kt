package com.marvellist.core.domain.model

/** [filter] only has a value when the text was understood as a phrase and not as a name */
data class SearchResult(
    val characters: List<CharacterModel>,
    val filter: CharacterFilter? = null
)
