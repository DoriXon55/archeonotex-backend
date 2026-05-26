package com.archeonotex.ai.services

import com.archeonotex.ai.dto.AiUsageStats
import com.archeonotex.common.enums.AiActionType
import com.archeonotex.user.models.User
import java.util.UUID


interface AiLimitService {
    fun checkLimit(user: User, actionType: AiActionType)
    fun recordUsage(user: User, actionType: AiActionType, entityId: UUID?)
    fun getUsageStats(user: User): AiUsageStats
}