package com.archeonotex.ai.repositories

import com.archeonotex.ai.models.AiUsageLog
import com.archeonotex.user.models.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.LocalDateTime
import java.util.UUID

interface AiUsageLogRepository : JpaRepository<AiUsageLog, UUID>{
    @Query(
        """
            SELECT COALESCE(SUM(a.creditsUsed), 0) FROM AiUsageLog a
            WHERE a.user.id = :userId
            AND a.createdAt >= :from
        """
    )
    fun sumCreditsUsedSince(from: LocalDateTime, userId: UUID) : Int


}