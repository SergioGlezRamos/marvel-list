package com.marvellist.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object CharacterListRoute

@Serializable
data class CharacterDetailRoute(val characterId: Int)

@Serializable
data object AboutRoute
