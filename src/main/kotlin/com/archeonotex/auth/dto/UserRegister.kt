package com.archeonotex.auth.dto

import com.archeonotex.common.enums.AuthProvider

data class UserRegister(
    val email: String,
    val password: String,
    val fullName: String,
)
