package com.marvellist.data.net.model

import kotlinx.serialization.Serializable

@Serializable
class DataApiMarvelModel(
    val offset : Int?,
    val limit : Int?,
    val total : Int?,
    val count : Int?,
    val results : List<CharacterApiMarvelModel>
)