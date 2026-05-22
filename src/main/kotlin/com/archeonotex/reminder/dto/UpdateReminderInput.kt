package com.archeonotex.reminder.dto

import java.time.LocalDate

data class UpdateReminderInput(
    val title: String?,
    val description: String?,
    val remindAt: LocalDate?,
    val isDismissed: Boolean?
)
