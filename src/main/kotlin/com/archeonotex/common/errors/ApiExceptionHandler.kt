package com.archeonotex.common.errors

import com.archeonotex.common.config.InvalidCursorException
import com.archeonotex.common.config.TooManyOperationsException
import com.archeonotex.common.config.UnsupportedProtocolException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice


data class ApiError(val code: String)



@RestControllerAdvice
class ApiExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(InvalidCredentialsException::class)
    fun handleInvalidCredentials(e: InvalidCredentialsException): ResponseEntity<ApiError> {
        log.debug("Authentication failed: {}", e.message)
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiError("INVALID_CREDENTIALS"))
    }

    @ExceptionHandler(InvalidCursorException::class)
    fun handleInvalidCursor(e: InvalidCursorException): ResponseEntity<ApiError> {
        log.debug("Invalid pull cursor: {}", e.cursor)
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiError("INVALID_CURSOR"))
    }

    @ExceptionHandler(UnsupportedProtocolException::class)
    fun handleUnsupportedProtocol(e: UnsupportedProtocolException): ResponseEntity<ApiError> {
        log.debug("Unsupported sync protocol: {}", e.protocol)
        return ResponseEntity.status(HttpStatus.UPGRADE_REQUIRED).body(ApiError("UPGRADE_REQUIRED"))
    }

    @ExceptionHandler(TooManyOperationsException::class)
    fun handleTooManyOperations(e: TooManyOperationsException): ResponseEntity<ApiError> {
        log.debug("Push with too many operations: {}", e.count)
        return ResponseEntity.status(413).body(ApiError("TOO_MANY_OPERATIONS"))
    }
}