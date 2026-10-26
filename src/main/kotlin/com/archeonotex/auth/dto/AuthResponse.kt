package com.archeonotex.auth.dto

import com.archeonotex.user.dto.UserProfileResponse

/** Response of /auth/google and /auth/refresh */
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: UserProfileResponse,
)