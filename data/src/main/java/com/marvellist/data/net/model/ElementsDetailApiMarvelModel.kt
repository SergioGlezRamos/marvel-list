package com.marvellist.data.net.model

import kotlinx.serialization.Serializable

@Serializable
class ElementsDetailApiMarvelModel(
    val offset : Int?,
    val limit : Int?,
    val total : Int?,
    val count : Int?,
    val results : List<ElementDetailApiMarvelModel>
)