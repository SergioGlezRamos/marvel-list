package com.marvellist.data.net.model

import kotlinx.serialization.Serializable

@Serializable
class UrlApiMarvelModel(
    val type: String?,
    val url: String?
)