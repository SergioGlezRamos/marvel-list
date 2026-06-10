package com.marvellist.core.data.net

import com.marvellist.core.domain.EXCEPTION_CODE_BAD_REQUEST
import com.marvellist.core.domain.EXCEPTION_CODE_NOT_FOUND
import com.marvellist.core.domain.exception.BadRequestException
import com.marvellist.core.domain.exception.ErrorHandler
import com.marvellist.core.domain.exception.InternalServerException
import com.marvellist.core.domain.exception.NotFoundException
import javax.inject.Inject

class ApiErrorHandler @Inject constructor() : ErrorHandler {

    override fun getException(code: Int): Throwable {
        return when (code) {
            EXCEPTION_CODE_BAD_REQUEST -> BadRequestException()
            EXCEPTION_CODE_NOT_FOUND -> NotFoundException()
            else -> InternalServerException()
        }
    }
}
