package com.marvellist.feature.characters.list

import com.marvellist.core.domain.search.AiStatus

internal data class AiState(
    val status: AiStatus = AiStatus.UNAVAILABLE,
    val isReading: Boolean = false
)
