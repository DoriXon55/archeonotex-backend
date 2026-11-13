package com.archeonotex.sync.dto

data class PullResponse(
    val changes: List<SyncRecord>,
    val nextCursor: String,
    val hasMore: Boolean,
    val resyncRequired: Boolean = false,
)