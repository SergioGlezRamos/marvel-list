package com.marvellist.core.data.net.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CharacterApiModel(
    val id: Int,
    val name: String,
    @SerialName("powerstats")
    val powerStats: PowerStatsApiModel,
    val biography: BiographyApiModel,
    val connections: ConnectionsApiModel,
    val images: ImagesApiModel
)

@Serializable
data class PowerStatsApiModel(
    val intelligence: Int,
    val strength: Int,
    val speed: Int,
    val durability: Int,
    val power: Int,
    val combat: Int
)

@Serializable
data class BiographyApiModel(
    val fullName: String?,
    val aliases: List<String>,
    val placeOfBirth: String?,
    val firstAppearance: String?,
    val publisher: String?,
    val alignment: String?
)

@Serializable
data class ConnectionsApiModel(
    val groupAffiliation: String?
)

@Serializable
data class ImagesApiModel(
    val lg: String?
)
