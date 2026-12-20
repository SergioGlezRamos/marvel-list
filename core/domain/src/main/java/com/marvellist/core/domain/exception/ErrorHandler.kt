package com.marvellist.core.domain.exception

interface ErrorHandler {

    fun getException(code: Int): Throwable
}
