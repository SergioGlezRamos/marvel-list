package com.marvellist.feature.characters.list

import androidx.annotation.StringRes

internal sealed interface RefreshState {
    data object Loading : RefreshState
    data object Done : RefreshState
    data class Failed(@param:StringRes val message: Int) : RefreshState
}
