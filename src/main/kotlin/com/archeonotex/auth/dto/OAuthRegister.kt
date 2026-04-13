package com.archeonotex.auth.dto

import com.archeonotex.common.enums.AuthProvider

data class OAuthRegister(
    val provider: AuthProvider,
    val providerId: String,
    val email: String,
    val fullName: String,
)
