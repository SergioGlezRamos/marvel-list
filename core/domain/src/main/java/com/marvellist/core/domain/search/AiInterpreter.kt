package com.marvellist.core.domain.search

import com.marvellist.core.domain.model.CharacterFilter

enum class AiStatus {
    /** The phone cannot run the model */
    UNAVAILABLE,

    /** The phone can run it, but the model has to be downloaded first */
    DOWNLOADABLE,
    DOWNLOADING,
    READY
}

/** Reads phrases with a language model. It never throws: a failure is the same as not understanding the text */
interface AiInterpreter {

    suspend fun getStatus(): AiStatus

    /** Suspends until the model is downloaded. Returns false when it fails */
    suspend fun download(): Boolean

    suspend fun interpret(text: String): CharacterFilter?
}
