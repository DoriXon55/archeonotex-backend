package com.archeonotex.sync.service

import com.archeonotex.sync.dto.PullRequest
import com.archeonotex.sync.dto.PullResponse
import com.archeonotex.sync.dto.PushRequest
import com.archeonotex.sync.dto.PushResponse
import com.archeonotex.sync.handlers.SyncEntityHandler
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Isolation
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.PostMapping
import java.util.UUID

@Service
class SyncServiceImpl(
    handlers: List<SyncEntityHandler>,
    private val jdbc: JdbcClient,
) : SyncService {

    private val handlers: Map<String, SyncEntityHandler> = handlers.associateBy { it.entityType }


    @Transactional
    @PostMapping("/push")
    override fun push(
        request: PushRequest,
        userId: UUID
    ): PushResponse {
        val results = request.operations.map { op ->

        }

        return PushResponse(results)
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    override fun pull(
        request: PullRequest,
        userId: UUID
    ): PullResponse {
        TODO("Not yet implemented")
    }

    init {
        require(this.handlers.size == handlers.size) { "Two sync handlers with the same entityType" }
    }
}