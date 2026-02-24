package com.marvellist.data.net.model

import kotlinx.serialization.Serializable

@Serializable
class ElementDetailApiMarvelModel(
    val id: Int?,
    val title: String?,
    val description: String?,
    val thumbnail: ThumbnailApiMarvelModel?
)

