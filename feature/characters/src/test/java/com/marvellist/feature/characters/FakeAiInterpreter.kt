package com.marvellist.feature.characters

import com.marvellist.core.domain.model.CharacterFilter
import com.marvellist.core.domain.search.AiInterpreter
import com.marvellist.core.domain.search.AiStatus

class FakeAiInterpreter(
    private var status: AiStatus = AiStatus.UNAVAILABLE,
    private val answer: CharacterFilter? = null
) : AiInterpreter {

    override suspend fun getStatus(): AiStatus = status

    override suspend fun download(): Boolean {
        status = AiStatus.READY
        return true
    }

    override suspend fun interpret(text: String): CharacterFilter? = answer
}
