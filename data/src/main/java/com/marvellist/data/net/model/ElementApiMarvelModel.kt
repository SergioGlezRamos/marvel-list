package com.marvellist.data.net.model

import kotlinx.serialization.Serializable

@Serializable
class ElementApiMarvelModel(
    val available: Int?,
    val returned: Int?,
    val collectionURI: String?,
    val items: List<ItemApiMarvelModel>
)