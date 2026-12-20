package com.marvellist.core.domain.exception

import java.io.IOException

class TimeoutException(
    message: String = "Timeout exception",
    cause: Throwable? = null
) : IOException(message, cause)
