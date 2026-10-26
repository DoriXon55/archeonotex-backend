package com.archeonotex.sync.dto

import com.archeonotex.common.enums.OperationType
import java.util.UUID

data class PushOperation(
    val opId: UUID,
    val entityType: String,
    val entityId: UUID,
    val operation: OperationType,
    val baseVersion: Long,
    val payload: Map<String, Any?>,
)