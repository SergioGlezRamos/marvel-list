package com.marvellist.data.net.model

import kotlinx.serialization.Serializable

@Serializable
class ResponseCharacterMarvelApi (
    val code : Int?,
    val status : String?,
    val copyRight : String?,
    val attributionText : String?,
    val attibutionHTML : String?,
    val etag : String?,
    val data: DataApiMarvelModel
    )