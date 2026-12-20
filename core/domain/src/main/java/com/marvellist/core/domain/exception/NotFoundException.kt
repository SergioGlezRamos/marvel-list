package com.marvellist.core.domain.exception

import com.marvellist.core.domain.EXCEPTION_CODE_NOT_FOUND

class NotFoundException(
    code: Int = EXCEPTION_CODE_NOT_FOUND,
    title: String = "Error",
    description: String = "Not found"
) : BaseException(code, title, description)
