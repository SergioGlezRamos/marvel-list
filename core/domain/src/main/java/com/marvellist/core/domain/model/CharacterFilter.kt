package com.marvellist.core.domain.model

import com.marvellist.core.domain.text.containsWords

// Around a quarter of the characters are above or below these values
private const val HIGH_STAT = 75
private const val LOW_STAT = 30

/** What the user is looking for. The empty values do not filter anything */
data class CharacterFilter(
    val name: String = "",
    val alignment: Alignment? = null,
    val highStats: Set<PowerStat> = emptySet(),
    val lowStats: Set<PowerStat> = emptySet(),
    val affiliation: String? = null
) {
    val isEmpty: Boolean
        get() = this == EMPTY

    /** The name is not checked here because the repository already searches by it */
    fun matches(character: CharacterModel): Boolean =
        (alignment == null || character.biography.alignment == alignment.apiValue) &&
            highStats.all { character.powerStats[it] >= HIGH_STAT } &&
            lowStats.all { character.powerStats[it] <= LOW_STAT } &&
            (affiliation == null || character.affiliations.orEmpty().containsWords(affiliation))

    /** The ones that stand out the most in the requested stats go first */
    fun sort(characters: List<CharacterModel>): List<CharacterModel> =
        if (highStats.isEmpty() && lowStats.isEmpty()) {
            characters
        } else {
            characters.sortedByDescending { character ->
                highStats.sumOf { character.powerStats[it] } - lowStats.sumOf { character.powerStats[it] }
            }
        }

    companion object {
        val EMPTY = CharacterFilter()
    }
}
