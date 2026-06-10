package com.marvellist.ui.common

import androidx.annotation.StringRes
import com.marvellist.R
import com.marvellist.core.domain.exception.HostException
import com.marvellist.core.domain.exception.NoInternetException
import com.marvellist.core.domain.exception.TimeoutException

@StringRes
fun Throwable.toErrorMessage(): Int = when (this) {
    is NoInternetException, is HostException -> R.string.error_no_internet
    is TimeoutException -> R.string.error_timeout
    else -> R.string.error_generic
}
