package com.archeonotex.ai.services

import com.archeonotex.ai.dto.AiUsageStats
import com.archeonotex.ai.models.AiUsageLog
import com.archeonotex.ai.repositories.AiUsageLogRepository
import com.archeonotex.common.enums.AiActionType
import com.archeonotex.common.enums.SubscriptionType
import com.archeonotex.user.models.User
import graphql.GraphQLException
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.util.UUID


@Service
@Transactional
class AiLimitServiceImpl(
    private val aiUsageLogRepository: AiUsageLogRepository
) : AiLimitService {

    companion object {
        private const val PRO_CREDITS_LIMIT = 100
    }
    override fun checkLimit(
        user: User,
        actionType: AiActionType
    ) {
        if (user.subscription.name == "FREE"){
            throw GraphQLException("User does not have a PRO subscription")
        }
        val used = aiUsageLogRepository.sumCreditsUsedSince(startOfMonth(), user.id!!)

        if (used + actionType.creditCost > PRO_CREDITS_LIMIT){
            val remaining = PRO_CREDITS_LIMIT - used
            throw GraphQLException("Insufficient credits. You have $remaining credits."
            + "This action requires ${actionType.creditCost} credits.")
        }
    }

    override fun recordUsage(
        user: User,
        actionType: AiActionType,
        entityId: UUID?
    ) {
        val used = aiUsageLogRepository.sumCreditsUsedSince(startOfMonth(), user.id!!)

        if (used + actionType.creditCost > PRO_CREDITS_LIMIT) {
            throw GraphQLException("Limit kredytów przekroczony.")
        }
        aiUsageLogRepository.save(
            AiUsageLog(
                user = user,
                actionType = actionType,
                entityId = entityId,
                creditsUsed = actionType.creditCost
            )
        )
    }

    override fun getUsageStats(user: User): AiUsageStats {
        val used = aiUsageLogRepository.sumCreditsUsedSince(startOfMonth(), user.id!!)
        return AiUsageStats(
            usesRemaining = maxOf(0, PRO_CREDITS_LIMIT - used),
            usesTotal = PRO_CREDITS_LIMIT,
            resetsAt = startOfMonth().plusMonths(1).toString()
        )
    }

    private fun startOfMonth(): LocalDateTime =
        LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0)
}