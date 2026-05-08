package com.archeonotex.user.dto

import com.archeonotex.common.enums.SubscriptionType
import com.archeonotex.subscription.Subscription

data class UpdateUserInput(
    val fullName: String? = null,
    val subscription: SubscriptionType? = null
)
