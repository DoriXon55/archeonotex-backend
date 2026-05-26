package com.archeonotex.ai.resolver

import com.archeonotex.ai.dto.AiDescriptionResult
import com.archeonotex.ai.dto.AiUsageStats
import com.archeonotex.ai.services.AiDescriptionService
import com.archeonotex.ai.services.AiLimitService
import com.archeonotex.auth.config.UserPrincipal
import com.archeonotex.common.enums.AiActionType
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.stereotype.Controller
import java.util.UUID

@Controller
class AiResolver(
    private val aiLimitService: AiLimitService,
    private val aiDescriptionService: AiDescriptionService
) {

    @QueryMapping
    fun myAiUsage(
        @AuthenticationPrincipal principal: UserPrincipal
    ): AiUsageStats {
        return aiLimitService.getUsageStats(principal.user)
    }

    @MutationMapping
    fun generateFindDescription(
        @Argument findId: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ): AiDescriptionResult {
        aiLimitService.checkLimit(principal.user, AiActionType.FIND_DESCRIPTION)
        val result = aiDescriptionService.generateFindDescription(findId, principal.user)
        aiLimitService.recordUsage(principal.user, AiActionType.FIND_DESCRIPTION, findId)
        return result
    }

    @MutationMapping
    fun generateNoteDescription(
        @Argument noteId: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ): AiDescriptionResult {
        aiLimitService.checkLimit(principal.user, AiActionType.NOTE_DESCRIPTION)
        val result = aiDescriptionService.generateNoteDescription(noteId, principal.user)
        aiLimitService.recordUsage(principal.user, AiActionType.NOTE_DESCRIPTION, noteId)
        return result
    }
}