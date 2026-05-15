package com.archeonotex.note.dto

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class UpdateNoteInput(
    val title: String?,
    val content: String?,
    val categoryIds: List<UUID>?,
    val latitude: BigDecimal?,
    val altitude: BigDecimal?,
    val longitude: BigDecimal?,
    val recordedAt: LocalDateTime?,
    val aiDescription: String?,
    val aiAnalyzedAt: LocalDateTime?
)