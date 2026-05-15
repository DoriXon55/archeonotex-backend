package com.archeonotex.note.dto

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class CreateNoteInput(
    val title: String,
    val projectId: UUID,
    val categoryIds: List<UUID>,
    val content: String?,
    val latitude: BigDecimal?,
    val altitude: BigDecimal?,
    val longitude: BigDecimal?,
    val recordedAt: LocalDateTime?,
    val aiDescription: String?,
    val aiAnalyzedAt: LocalDateTime?,
)
