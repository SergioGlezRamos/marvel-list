package com.marvellist.ui.common

import com.marvellist.core.domain.model.BiographyModel
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.model.PowerStatsModel

internal val previewCharacter = CharacterModel(
    id = 1,
    name = "Spider-Man",
    imageUrl = null,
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
        aliases = listOf("Spidey", "Wall-crawler"),
        placeOfBirth = "New York, New York",
        firstAppearance = "Amazing Fantasy #15",
        alignment = "good"
    ),
    affiliations = "Avengers"
)
