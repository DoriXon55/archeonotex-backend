package com.archeonotex.common.errors

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice


/** Error body: a stable code the app can switch on. Details stay in the server log, not in the response. */
data class ApiError(val code: String)


/**
 * Maps exceptions to HTTP status codes in one place (replaces the former GraphQLException handling).
 * Sync errors (e.g. 426 for an unsupported protocol version) will be added here as well.
 */
@RestControllerAdvice
class ApiExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(InvalidCredentialsException::class)
    fun handleInvalidCredentials(e: InvalidCredentialsException): ResponseEntity<ApiError> {
        log.debug("Authentication failed: {}", e.message)
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiError("INVALID_CREDENTIALS"))
    }
}
