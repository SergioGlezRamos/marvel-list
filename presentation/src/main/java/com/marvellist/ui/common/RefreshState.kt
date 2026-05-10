package com.marvellist.ui.common

import androidx.annotation.StringRes

sealed interface RefreshState {
    data object Loading : RefreshState
    data object Done : RefreshState
    data class Failed(@param:StringRes val message: Int) : RefreshState
}
