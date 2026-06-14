package com.marvellist.core.data.local.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val imageUrl: String?,
    @Embedded val powerStats: PowerStatsEntity,
    @Embedded val biography: BiographyEntity,
    val affiliations: String?
)

data class PowerStatsEntity(
    val intelligence: Int,
    val strength: Int,
    val speed: Int,
    val durability: Int,
    val power: Int,
    val combat: Int
)

data class BiographyEntity(
    val fullName: String?,
    val aliases: List<String>,
    val placeOfBirth: String?,
    val firstAppearance: String?,
    val alignment: String?
)
