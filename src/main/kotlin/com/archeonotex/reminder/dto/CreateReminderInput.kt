package com.archeonotex.reminder.dto

import com.archeonotex.common.enums.ReminderType
import java.time.LocalDateTime
import java.util.UUID

data class CreateReminderInput(
    val projectId: UUID,
    val title: String,
    val description: String?,
    val type: ReminderType,
    val daysBefore: Int,
    val permitExpiresAt: LocalDateTime?,
    val reportDeadlineAt: LocalDateTime?
)
