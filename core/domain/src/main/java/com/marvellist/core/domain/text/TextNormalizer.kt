package com.marvellist.core.domain.text

import java.text.Normalizer
import java.util.Locale

private val Accents = Regex("\\p{Mn}+")
private val Separators = Regex("[^a-z0-9]+")

/** Lowercase words without accents or punctuation, so "X-Men" and "x men" are the same */
fun String.toPlainWords(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(Accents, "")
        .lowercase(Locale.ROOT)
        .replace(Separators, " ")
        .trim()

/** Looks for whole words, so "Hydra" is not found in "Hydraulic" */
fun String.containsWords(words: String): Boolean =
    " ${toPlainWords()} ".contains(" ${words.toPlainWords()} ")
