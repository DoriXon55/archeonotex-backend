package com.archeonotex.auth.dto

import com.archeonotex.user.dto.UserProfileResponse

data class AuthPayload(
    val accessToken: String,
    val refreshToken: String,
    val user: UserProfileResponse
)
