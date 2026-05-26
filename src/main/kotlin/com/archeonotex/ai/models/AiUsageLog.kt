// ai/models/AiUsageLog.kt
package com.archeonotex.ai.models

import com.archeonotex.common.enums.AiActionType
import com.archeonotex.user.models.User
import jakarta.persistence.*
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "ai_usage_log")
@EntityListeners(AuditingEntityListener::class)
class AiUsageLog(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 30)
    val actionType: AiActionType,

    @Column(name = "entity_id")
    val entityId: UUID? = null,

    @Column(name = "tokens_used")
    val tokensUsed: Int? = null,

    @Column(name = "credits_used", nullable = false)
    val creditsUsed: Int,

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)