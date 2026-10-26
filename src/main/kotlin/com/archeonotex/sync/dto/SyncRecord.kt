package com.archeonotex.sync.dto

import java.util.UUID

data class SyncRecord(
    val entityType: String,
    val entityId: UUID,
    val version: Long,
    val deleted: Boolean,
    val payload: Map<String, Any?>,
)
