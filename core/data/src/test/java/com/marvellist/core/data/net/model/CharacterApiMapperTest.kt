package com.marvellist.core.data.net.model

import com.marvellist.core.data.characterApiModel
import com.marvellist.core.domain.model.BiographyModel
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.model.PowerStatsModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CharacterApiMapperTest {

    @Test
    fun `maps every field to the domain model`() {
        val expected = CharacterModel(
            id = 1,
            name = "Spider-Man",
            imageUrl = "https://example.com/lg/1.jpg",
            powerStats = PowerStatsModel(
                intelligence = 90,
                strength = 55,
                speed = 67,
                durability = 75,
                power = 74,
                combat = 85
            ),
            biography = BiographyModel(
                fullName = "Peter Parker",
                aliases = listOf("Spidey"),
                placeOfBirth = "New York, New York",
                firstAppearance = "Amazing Fantasy #15",
                alignment = "good"
            ),
            affiliations = "Avengers"
        )

        assertEquals(expected, characterApiModel().toDomainModel())
    }

    @Test
    fun `maps unknown values to null`() {
        val character = characterApiModel(
            fullName = "",
            placeOfBirth = "-",
            groupAffiliation = null
        ).toDomainModel()

        assertNull(character.biography.fullName)
        assertNull(character.biography.placeOfBirth)
        assertNull(character.affiliations)
    }

    @Test
    fun `removes unknown aliases`() {
        val character = characterApiModel(aliases = listOf("-", "Spidey", "")).toDomainModel()

        assertEquals(listOf("Spidey"), character.biography.aliases)
    }
}
