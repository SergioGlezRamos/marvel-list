package com.marvellist.core.domain.model

data class CharacterModel(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val powerStats: PowerStatsModel,
    val biography: BiographyModel,
    val affiliations: String?
)
