package com.archeonotex.auth.dto

import com.archeonotex.common.enums.AuthProvider

data class UserLogin(
    val email: String,
    val password: String
)
