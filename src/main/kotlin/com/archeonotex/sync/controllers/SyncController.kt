package com.archeonotex.sync.controllers

import com.archeonotex.auth.config.AuthUser
import com.archeonotex.common.config.requireOperationLimit
import com.archeonotex.common.config.requireSupportedProtocol
import com.archeonotex.sync.dto.PullRequest
import com.archeonotex.sync.dto.PullResponse
import com.archeonotex.sync.dto.PushRequest
import com.archeonotex.sync.dto.PushResponse
import com.archeonotex.sync.service.SyncService
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping(path = ["/sync"])
class SyncController(
    private val syncService: SyncService
) {

    @PostMapping("/push")
    fun push(
        @RequestBody request: PushRequest,
        @AuthenticationPrincipal user: AuthUser,
    ) : PushResponse{
        requireSupportedProtocol(request.protocol)
        requireOperationLimit(request.operations.size)
        return syncService.push(request, user.id)
    }

    @PostMapping("/pull")
    fun pull(
        @RequestBody request: PullRequest,
        @AuthenticationPrincipal user: AuthUser,
    ) : PullResponse {
        requireSupportedProtocol(request.protocol)
        return syncService.pull(request, user.id)
    }


}