package com.archeonotex.artifacts.dto

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class UpdateArtifactInput(
    val noteId: UUID?,
    val artifactNumber: String?,
    val name: String?,
    val material: String?,
    val dimensions: String?,
    val weight: BigDecimal?,
    val conditionState: String?,
    val context: String?,
    val depth: BigDecimal?,
    val latitude: BigDecimal?,
    val longitude: BigDecimal?,
    val recordedAt: Instant?,
)
