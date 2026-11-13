package com.archeonotex.user.dto

import java.util.UUID

data class UserProfileResponse(
    val id: UUID,
    val email: String,
    val fullName: String?,
)
