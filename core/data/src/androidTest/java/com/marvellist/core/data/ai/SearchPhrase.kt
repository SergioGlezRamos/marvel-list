package com.marvellist.core.data.ai

import com.marvellist.core.domain.model.Alignment
import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.model.PowerStat

internal class SearchPhrase(
    val english: String,
    val spanish: String,
    val french: String,
    val expected: CharacterFilter
)

/** The same ten searches in every language. None of them appears in the instructions of the model */
internal val SearchPhrases = listOf(
    SearchPhrase(
        english = "strong villains",
        spanish = "villanos fuertes",
        french = "des méchants forts",
        expected = CharacterFilter(alignment = Alignment.BAD, highStats = setOf(PowerStat.STRENGTH))
    ),
    SearchPhrase(
        english = "fast heroes of the X-Men",
        spanish = "héroes rápidos de la Patrulla X",
        french = "des héros rapides des X-Men",
        expected = CharacterFilter(
            alignment = Alignment.GOOD,
            highStats = setOf(PowerStat.SPEED),
            affiliation = "X-Men"
        )
    ),
    SearchPhrase(
        english = "bad guys who are really smart",
        spanish = "malos que sean muy listos",
        french = "des méchants très intelligents",
        expected = CharacterFilter(alignment = Alignment.BAD, highStats = setOf(PowerStat.INTELLIGENCE))
    ),
    SearchPhrase(
        english = "characters that run like the wind",
        spanish = "personajes que corren como el viento",
        french = "des personnages qui courent comme le vent",
        expected = CharacterFilter(highStats = setOf(PowerStat.SPEED))
    ),
    SearchPhrase(
        english = "heroes that are not very strong",
        spanish = "héroes que no sean muy fuertes",
        french = "des héros pas très forts",
        expected = CharacterFilter(alignment = Alignment.GOOD, lowStats = setOf(PowerStat.STRENGTH))
    ),
    SearchPhrase(
        english = "members of the Fantastic Four",
        spanish = "miembros de los Cuatro Fantásticos",
        french = "les membres des Quatre Fantastiques",
        expected = CharacterFilter(affiliation = "Fantastic Four")
    ),
    SearchPhrase(
        english = "evil geniuses",
        spanish = "genios del mal",
        french = "des génies du mal",
        expected = CharacterFilter(alignment = Alignment.BAD, highStats = setOf(PowerStat.INTELLIGENCE))
    ),
    SearchPhrase(
        english = "someone who can take any hit",
        spanish = "alguien que aguante cualquier golpe",
        french = "quelqu'un qui encaisse tous les coups",
        expected = CharacterFilter(highStats = setOf(PowerStat.DURABILITY))
    ),
    SearchPhrase(
        english = "slow but powerful characters",
        spanish = "personajes lentos pero poderosos",
        french = "des personnages lents mais puissants",
        expected = CharacterFilter(highStats = setOf(PowerStat.POWER), lowStats = setOf(PowerStat.SPEED))
    ),
    SearchPhrase(
        english = "good guys with a huge brain",
        spanish = "buenos con un cerebro enorme",
        french = "des gentils avec un énorme cerveau",
        expected = CharacterFilter(alignment = Alignment.GOOD, highStats = setOf(PowerStat.INTELLIGENCE))
    )
)
