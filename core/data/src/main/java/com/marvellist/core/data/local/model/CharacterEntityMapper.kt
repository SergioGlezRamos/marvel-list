package com.marvellist.core.data.local.model

import com.marvellist.core.domain.model.BiographyModel
import com.marvellist.core.domain.model.CharacterModel
import com.marvellist.core.domain.model.PowerStatsModel

fun CharacterModel.toEntity(): CharacterEntity =
    CharacterEntity(
        id = id,
        name = name,
        imageUrl = imageUrl,
        powerStats = with(powerStats) {
            PowerStatsEntity(intelligence, strength, speed, durability, power, combat)
        },
        biography = with(biography) {
            BiographyEntity(fullName, aliases, placeOfBirth, firstAppearance, alignment)
        },
        affiliations = affiliations
    )

fun CharacterEntity.toDomainModel(): CharacterModel =
    CharacterModel(
        id = id,
        name = name,
        imageUrl = imageUrl,
        powerStats = with(powerStats) {
            PowerStatsModel(intelligence, strength, speed, durability, power, combat)
        },
        biography = with(biography) {
            BiographyModel(fullName, aliases, placeOfBirth, firstAppearance, alignment)
        },
        affiliations = affiliations
    )
