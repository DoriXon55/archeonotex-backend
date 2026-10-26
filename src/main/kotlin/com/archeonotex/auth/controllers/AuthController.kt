package com.archeonotex.auth.controllers

import com.archeonotex.auth.dto.AuthResponse
import com.archeonotex.auth.dto.GoogleLoginRequest
import com.archeonotex.auth.dto.RefreshTokenRequest
import com.archeonotex.auth.services.AuthService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

/**
 * POST /auth/google   { idToken }      -> 200 AuthResponse | 401
 * POST /auth/refresh  { refreshToken } -> 200 AuthResponse | 401
 * POST /auth/logout   { refreshToken } -> 204
 */
@RestController
@RequestMapping("/auth")
class AuthController(private val authService: AuthService) {

    @PostMapping("/google")
    fun loginWithGoogle(@RequestBody request: GoogleLoginRequest): AuthResponse =
        authService.loginWithGoogle(request.idToken)

    @PostMapping("/refresh")
    fun refresh(@RequestBody request: RefreshTokenRequest): AuthResponse =
        authService.refresh(request.refreshToken)

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun logout(@RequestBody request: RefreshTokenRequest) {
        authService.logout(request.refreshToken)
    }
}