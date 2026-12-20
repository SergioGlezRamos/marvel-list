package com.marvellist.core.domain.model

data class BiographyModel(
    val fullName: String?,
    val aliases: List<String>,
    val placeOfBirth: String?,
    val firstAppearance: String?,
    val alignment: String?
)
