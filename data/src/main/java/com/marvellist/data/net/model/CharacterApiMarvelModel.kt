package com.marvellist.data.net.model

import kotlinx.serialization.Serializable

@Serializable
class CharacterApiMarvelModel(
    val id: Int?,
    val name: String?,
    val description: String?,
    val modified: String?,
    val thumbnail: ThumbnailApiMarvelModel?,
    val resourceURI: String?,
    val comics: ElementApiMarvelModel?,
    val series: ElementApiMarvelModel?,
    val stories: ElementApiMarvelModel?,
    val events: ElementApiMarvelModel?,
    val urls: List<UrlApiMarvelModel>
)