package com.archeonotex.sync.dto

import com.archeonotex.common.enums.PushStatus
import java.util.UUID

data class PushResult(
    val opId: UUID,
    val status: PushStatus,
    val version: Long? = null,
    val reason: String? = null,
    val serverRecord: SyncRecord? = null,
)