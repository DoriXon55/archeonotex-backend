package com.archeonotex.ai.services

import com.archeonotex.ai.dto.AiDescriptionResult
import com.archeonotex.user.models.User
import java.util.UUID

interface AiDescriptionService {
    fun generateFindDescription(findId: UUID, user: User) : AiDescriptionResult
    fun generateNoteDescription(nodeId: UUID, user: User) : AiDescriptionResult
}