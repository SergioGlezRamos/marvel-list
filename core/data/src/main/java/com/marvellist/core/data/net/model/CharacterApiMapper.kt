package com.marvellist.core.data.net.model

import com.marvellist.core.domain.model.BiographyModel
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.model.PowerStatsModel

// The API uses a dash for the values it does not know
private const val UNKNOWN_VALUE = "-"

fun CharacterApiModel.toDomainModel(): CharacterModel =
    CharacterModel(
        id = id,
        name = name,
        imageUrl = images.lg,
        powerStats = powerStats.toDomainModel(),
        biography = biography.toDomainModel(),
        affiliations = connections.groupAffiliation.orNullIfUnknown()
    )

private fun PowerStatsApiModel.toDomainModel(): PowerStatsModel =
    PowerStatsModel(
        intelligence = intelligence,
        strength = strength,
        speed = speed,
        durability = durability,
        power = power,
        combat = combat
    )

private fun BiographyApiModel.toDomainModel(): BiographyModel =
    BiographyModel(
        fullName = fullName.orNullIfUnknown(),
        aliases = aliases.mapNotNull { it.orNullIfUnknown() },
        placeOfBirth = placeOfBirth.orNullIfUnknown(),
        firstAppearance = firstAppearance.orNullIfUnknown(),
        alignment = alignment.orNullIfUnknown()
    )

private fun String?.orNullIfUnknown(): String? =
    this?.trim()?.takeUnless { it.isEmpty() || it == UNKNOWN_VALUE }
