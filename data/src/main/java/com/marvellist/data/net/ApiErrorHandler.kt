package com.marvellist.data.net

import com.marvellist.domain.EXCEPTION_CODE_BAD_REQUEST
import com.marvellist.domain.EXCEPTION_CODE_NOT_FOUND
import com.marvellist.domain.exception.BadRequestException
import com.marvellist.domain.exception.ErrorHandler
import com.marvellist.domain.exception.InternalServerException
import com.marvellist.domain.exception.NotFoundException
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
