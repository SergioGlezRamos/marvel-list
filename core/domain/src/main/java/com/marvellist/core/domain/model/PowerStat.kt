package com.marvellist.core.domain.model

enum class PowerStat {
    INTELLIGENCE,
    STRENGTH,
    SPEED,
    DURABILITY,
    POWER,
    COMBAT
}

operator fun PowerStatsModel.get(stat: PowerStat): Int = when (stat) {
    PowerStat.INTELLIGENCE -> intelligence
    PowerStat.STRENGTH -> strength
    PowerStat.SPEED -> speed
    PowerStat.DURABILITY -> durability
    PowerStat.POWER -> power
    PowerStat.COMBAT -> combat
}
