package com.archeonotex.ai.dto

import java.util.UUID

data class AiDescriptionResult(
    val entityId: UUID,
    val description: String,
    val analyzedAt: String
)
