package com.archeonotex.reminder.dto

import java.time.LocalDateTime

data class UpdateReminderInput(
    val title: String?,
    val description: String?,
    val daysBefore: Int?,
    val permitExpiresAt: LocalDateTime?,
    val reportDeadlineAt: LocalDateTime?,
    val isDismissed: Boolean?
)
