package com.archeonotex.sync.service

import com.archeonotex.sync.dto.PullRequest
import com.archeonotex.sync.dto.PullResponse
import com.archeonotex.sync.dto.PushRequest
import com.archeonotex.sync.dto.PushResponse
import java.util.UUID

interface SyncService {
    fun push(request: PushRequest, userId: UUID) : PushResponse
    fun pull(request: PullRequest, userId: UUID) : PullResponse
}