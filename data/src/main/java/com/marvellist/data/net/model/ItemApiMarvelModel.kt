package com.marvellist.data.net.model

import kotlinx.serialization.Serializable

@Serializable
class ItemApiMarvelModel(
    val resourceURI: String?,
    val name: String?,
    val type: String?
)