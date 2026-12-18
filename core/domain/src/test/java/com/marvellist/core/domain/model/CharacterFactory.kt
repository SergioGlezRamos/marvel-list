package com.marvellist.core.domain.model

fun character(
    name: String,
    alignment: String? = "good",
    strength: Int = 50,
    speed: Int = 50,
    affiliations: String? = null
) = CharacterModel(
    id = name.hashCode(),
    name = name,
    imageUrl = null,
    powerStats = PowerStatsModel(
        intelligence = 50,
        strength = strength,
        speed = speed,
        durability = 50,
        power = 50,
        combat = 50
    ),
    biography = BiographyModel(
        fullName = null,
        aliases = emptyList(),
        placeOfBirth = null,
        firstAppearance = null,
        alignment = alignment
    ),
    affiliations = affiliations
)
