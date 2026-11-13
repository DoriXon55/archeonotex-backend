package com.archeonotex.common.errors

/** Bad Google token or refresh token. Turned into HTTP 401 by [ApiExceptionHandler]. */
class InvalidCredentialsException(message: String) : RuntimeException(message)