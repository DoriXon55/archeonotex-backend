package com.archeonotex.user.dto

import com.archeonotex.common.enums.AuthProvider

data class CreateUserInput(
    val email: String,
    val fullName: String,
    val password: String? = null,
    val provider: AuthProvider? = null
)
