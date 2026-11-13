package com.archeonotex.auth.dto

/** Body of /auth/refresh and /auth/logout. */
data class RefreshTokenRequest(
    val refreshToken: String,
)