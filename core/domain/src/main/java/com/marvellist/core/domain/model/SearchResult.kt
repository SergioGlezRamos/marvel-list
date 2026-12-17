package com.marvellist.core.domain.model

import com.marvellist.core.domain.search.Interpretation

/** [interpretation] only has a value when the text was understood as a phrase and not as a name */
data class SearchResult(
    val characters: List<CharacterModel>,
    val interpretation: Interpretation? = null
)
