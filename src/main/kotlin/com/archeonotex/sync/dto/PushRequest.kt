package com.archeonotex.sync.dto

import java.util.UUID

data class PushRequest(val protocol: Int, val deviceId: UUID, val operations: List<PushOperation>)