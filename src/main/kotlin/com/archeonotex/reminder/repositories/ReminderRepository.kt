package com.archeonotex.reminder.repositories

import com.archeonotex.common.enums.ReminderType
import com.archeonotex.reminder.models.Reminder
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ReminderRepository : JpaRepository<Reminder, UUID> {
    fun findAllByProjectId(projectId: UUID): List<Reminder>
    fun deleteByProjectIdAndTypeIn(projectId: UUID, type: List<ReminderType>)
}