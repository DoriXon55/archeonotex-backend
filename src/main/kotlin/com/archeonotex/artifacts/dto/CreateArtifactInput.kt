package com.archeonotex.artifacts.dto

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class CreateArtifactInput(
    val projectId: UUID,
    val noteId: UUID?,
    val findNumber: String,
    val name: String,
    val material: String,
    val dimensions: String,
    val weight: BigDecimal,
    val conditionState: String,
    val context: String,
    val depth: BigDecimal,
    val latitude: BigDecimal,
    val longitude: BigDecimal,
    val createdAt: LocalDateTime,
    val recordedAt: LocalDateTime
)
