package com.archeonotex.user.models

import com.archeonotex.user.dto.UserProfileResponse

fun User.toProfileResponse() = UserProfileResponse(
    id = this.id!!,
    email = this.email,
    fullName = this.fullName,
    subscription = this.subscription,
    createdAt = this.createdAt
)