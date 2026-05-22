package com.archeonotex.reminder.dto

import java.time.LocalDate
import java.util.UUID

data class CreateReminderInput(
    val projectId: UUID,
    val title: String,
    val description: String?,
    val remindAt: LocalDate
)