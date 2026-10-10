package com.archeonotex.artifacts.dto

import java.time.Instant
import java.time.LocalDateTime
import java.util.UUID

data class AddArtifactPhotoInput(
    val artifactId: UUID,
    val storageKey: String,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String,
    val createdAt: Instant
)
