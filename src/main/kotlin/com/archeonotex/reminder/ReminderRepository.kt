package com.archeonotex.reminder

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ReminderRepository : JpaRepository<Reminder, UUID> {
}