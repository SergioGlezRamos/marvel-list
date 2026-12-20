package com.marvellist.core.data

import com.marvellist.core.data.net.model.BiographyApiModel
import com.marvellist.core.data.net.model.CharacterApiModel
import com.marvellist.core.data.net.model.ConnectionsApiModel
import com.marvellist.core.data.net.model.ImagesApiModel
import com.marvellist.core.data.net.model.PowerStatsApiModel

fun characterApiModel(
    id: Int = 1,
    name: String = "Spider-Man",
    fullName: String? = "Peter Parker",
    aliases: List<String> = listOf("Spidey"),
    placeOfBirth: String? = "New York, New York",
    publisher: String? = "Marvel Comics",
    groupAffiliation: String? = "Avengers"
) = CharacterApiModel(
    id = id,
    name = name,
    powerStats = PowerStatsApiModel(
        intelligence = 90,
        strength = 55,
        speed = 67,
        durability = 75,
        power = 74,
        combat = 85
    ),
    biography = BiographyApiModel(
        fullName = fullName,
        aliases = aliases,
        placeOfBirth = placeOfBirth,
        firstAppearance = "Amazing Fantasy #15",
        publisher = publisher,
        alignment = "good"
    ),
    connections = ConnectionsApiModel(groupAffiliation = groupAffiliation),
    images = ImagesApiModel(lg = "https://example.com/lg/$id.jpg")
)
