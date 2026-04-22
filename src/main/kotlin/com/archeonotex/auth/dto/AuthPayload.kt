package com.archeonotex.auth.dto

import com.archeonotex.user.models.User

data class AuthPayload(
    val accessToken: String,
    val refreshToken: String,
    val user: User
)
