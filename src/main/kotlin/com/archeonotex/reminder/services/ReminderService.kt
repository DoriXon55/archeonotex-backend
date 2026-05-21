package com.archeonotex.reminder.services

import com.archeonotex.reminder.dto.CreateReminderInput
import com.archeonotex.reminder.dto.UpdateReminderInput
import com.archeonotex.reminder.models.Reminder
import com.archeonotex.user.models.User
import java.util.UUID

interface ReminderService {
    fun getRemindersForProject(projectId: UUID, user: User) : List<Reminder>
    fun getReminder(id: UUID, user: User) : Reminder

    fun createReminder(input: CreateReminderInput, user: User) : Reminder
    fun updateReminder(input: UpdateReminderInput, user: User) : Reminder
    fun deleteReminder(id: UUID, user: User) : Boolean

}