package com.archeonotex.user.dto

import com.archeonotex.common.enums.SubscriptionType
import java.time.LocalDateTime
import java.util.UUID

data class UserProfileResponse(
    val id: UUID,
    val email: String,
    val fullName: String,
    val subscription: SubscriptionType,
    val createdAt: LocalDateTime,
)