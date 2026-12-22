package com.marvellist.core.data.net.model

private const val MARVEL_PUBLISHER = "Marvel Comics"

/** The API has an alias of the character instead of the publisher in some of them, like Thor or Deadpool */
private val MarvelAliases = setOf(
    "Angel",
    "Angel Salvadore",
    "Ant-Man",
    "Anti-Venom",
    "Anti-Vision",
    "Archangel",
    "Binary",
    "Boom-Boom",
    "Deadpool",
    "Evil Deadpool",
    "Gemini V",
    "Giant-Man",
    "Goliath",
    "Iron Lad",
    "Jean Grey",
    "Meltdown",
    "Ms Marvel II",
    "Phoenix",
    "Power Man",
    "Power Woman",
    "Rune King Thor",
    "Scorpion",
    "She-Thing",
    "Spider-Carnage",
    "Tempest",
    "Thunderbird II",
    "Toxin",
    "Venom III",
    "Vindicator II"
)

internal val CharacterApiModel.isFromMarvel: Boolean
    get() = biography.publisher == MARVEL_PUBLISHER || biography.publisher in MarvelAliases
