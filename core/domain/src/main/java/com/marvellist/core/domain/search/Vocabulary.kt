package com.marvellist.core.domain.search

import com.marvellist.core.domain.model.Alignment
import com.marvellist.core.domain.model.PowerStat

// All the words are in English, Spanish and French, without accents

internal val AlignmentWords: Map<String, Alignment> =
    words(
        Alignment.GOOD,
        "good hero heroes heroine heroines superhero superheroes",
        "bueno buenos buena buenas heroe heroina heroinas superheroe",
        "bon bons bonne bonnes gentil gentils gentille gentilles heros superheros"
    ) + words(
        Alignment.BAD,
        "bad evil villain villains supervillain supervillains",
        "mal malo malos mala malas malvado malvados malvada malvadas villano villanos villana villanas",
        "mechant mechants mechante mechantes mauvais vilain vilains supermechant supermechants"
    ) + words(
        Alignment.NEUTRAL,
        "neutral antihero antiheroes",
        "neutrales antiheroe",
        "neutre neutres antiheros"
    )

internal val HighStatWords: Map<String, PowerStat> =
    words(
        PowerStat.INTELLIGENCE,
        "smart smarter smartest intelligent intelligence clever genius geniuses brilliant",
        "inteligente inteligentes inteligencia listo listos lista listas genio genios brillante brillantes",
        "intelligents intelligente intelligentes genie genies malin malins brillant brillants"
    ) + words(
        PowerStat.STRENGTH,
        "strong stronger strongest strength",
        "fuerte fuertes fuerza",
        "fort forts forte fortes force"
    ) + words(
        PowerStat.SPEED,
        "fast faster fastest quick speed",
        "rapido rapidos rapida rapidas veloz veloces velocidad",
        "rapide rapides vite vitesse"
    ) + words(
        PowerStat.DURABILITY,
        "tough tougher toughest durable durability resistant resistance indestructible",
        "resistente resistentes resistencia durabilidad indestructibles",
        "resistants resistante resistantes solide solides durabilite"
    ) + words(
        PowerStat.POWER,
        "powerful power",
        "poderoso poderosos poderosa poderosas poder",
        "puissant puissants puissante puissantes puissance"
    ) + words(
        PowerStat.COMBAT,
        "combat fighter fighters fighting warrior warriors",
        "combate luchador luchadores luchadora luchadoras guerrero guerreros guerrera guerreras",
        "combattant combattants combattante combattantes guerrier guerriers guerriere guerrieres"
    )

internal val LowStatWords: Map<String, PowerStat> =
    words(
        PowerStat.STRENGTH,
        "weak weaker weakest",
        "debil debiles",
        "faible faibles"
    ) + words(
        PowerStat.SPEED,
        "slow slower slowest",
        "lento lentos lenta lentas",
        "lent lents lente lentes"
    ) + words(
        PowerStat.INTELLIGENCE,
        "dumb stupid",
        "tonto tontos tonta tontas estupido estupidos",
        "bete betes stupide stupides"
    )

/** They turn the word that comes after them into the opposite */
internal val NegativeWords: Set<String> =
    "no not non never without less least sin menos poco poca pas peu moins sans jamais".split(" ").toSet()

/** Team names as they appear in the affiliations of the API */
internal val Teams: Map<String, List<String>> = mapOf(
    "Avengers" to listOf("avengers", "avenger", "vengadores", "vengador", "vengeurs", "vengeur"),
    "X-Men" to listOf("x men", "xmen", "patrulla x"),
    "Fantastic Four" to listOf(
        "fantastic four", "fantastic 4", "cuatro fantasticos", "4 fantasticos",
        "quatre fantastiques", "4 fantastiques"
    ),
    "Defenders" to listOf("defenders", "defensores", "defenseurs"),
    "Guardians of the Galaxy" to listOf(
        "guardians of the galaxy", "guardianes de la galaxia", "gardiens de la galaxie"
    ),
    "S.H.I.E.L.D." to listOf("shield", "s h i e l d"),
    "Hydra" to listOf("hydra"),
    "New Mutants" to listOf("new mutants", "nuevos mutantes", "nouveaux mutants"),
    "New Warriors" to listOf("new warriors", "nuevos guerreros", "nouveaux guerriers"),
    "Masters of Evil" to listOf("masters of evil", "maestros del mal", "senores del mal", "maitres du mal"),
    "Hellfire Club" to listOf("hellfire club", "club fuego infernal", "club des damnes"),
    "Brotherhood of Evil Mutants" to listOf(
        "brotherhood of evil mutants", "brotherhood", "hermandad de mutantes diabolicos", "hermandad de mutantes",
        "confrerie des mauvais mutants", "confrerie"
    ),
    "Heroes for Hire" to listOf("heroes for hire", "heroes de alquiler", "heros a louer"),
    "Thunderbolts" to listOf("thunderbolts"),
    "Excalibur" to listOf("excalibur"),
    "X-Force" to listOf("x force")
)

private fun <T> words(meaning: T, vararg languages: String): Map<String, T> =
    languages.flatMap { it.split(" ") }.associateWith { meaning }

/** The only teams an interpreter can return */
val KnownTeams: Set<String> = Teams.keys
