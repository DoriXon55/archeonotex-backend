package com.archeonotex.reminder.services

import com.archeonotex.common.enums.ReminderType
import com.archeonotex.project.repositories.ProjectRepository
import com.archeonotex.reminder.dto.CreateReminderInput
import com.archeonotex.reminder.dto.UpdateReminderInput
import com.archeonotex.reminder.models.Reminder
import com.archeonotex.reminder.repositories.ReminderRepository
import com.archeonotex.user.models.User
import graphql.GraphQLException
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.util.UUID

@Service
@Transactional
class ReminderServiceImpl(
    private val reminderRepository: ReminderRepository,
    private val projectRepository: ProjectRepository
) : ReminderService {


    override fun getRemindersForProject(
        projectId: UUID,
        user: User
    ): List<Reminder> {
        val project = projectRepository.findById(projectId)
            .orElseThrow{ GraphQLException("Project not exists") }

        if (project.user.id != user.id) {
            throw GraphQLException("You don't have permission to access this project")
        }

        return reminderRepository.findAllByProjectId(projectId)
    }

    override fun getReminder(
        id: UUID,
        user: User
    ): Reminder {
        val reminder = reminderRepository.findById(id)
            .orElseThrow { GraphQLException("Reminder not found") }

        if (reminder.user.id != user.id) {
            throw GraphQLException("You don't have permission to access this reminder")
        }

        return reminder
    }

    override fun createReminder(
        input: CreateReminderInput,
        user: User
    ): Reminder {
        val project = projectRepository.findById(input.projectId)
            .orElseThrow { GraphQLException("Project not exists") }

        if (project.user.id != user.id) {
            throw GraphQLException("You don't have permission to create this reminder")
        }

        val newReminder = Reminder(
            project = project,
            user = user,
            title = input.title,
            description = input.description,
            type = ReminderType.CUSTOM,
            remindAt = input.remindAt,
            daysBefore = null
        )

        return reminderRepository.save(newReminder)
    }

    override fun updateReminder(
        id: UUID,
        input: UpdateReminderInput,
        user: User
    ): Reminder {
        val reminder = reminderRepository.findById(id)
            .orElseThrow { GraphQLException("Reminder not found") }

        if (reminder.user.id != user.id) {
            throw GraphQLException("You don't have permission to update this reminder")
        }

        if (reminder.type != ReminderType.CUSTOM) {
            if (input.title != null || input.description != null || input.remindAt != null) {
                throw GraphQLException("You can only update 'isDismissed' status for system-generated reminders. Edit the Project to change official dates.")
            }
            input.isDismissed?.let { reminder.isDismissed = it }
        } else {
            input.title?.let { reminder.title = it }
            input.description?.let { reminder.description = it }
            input.remindAt?.let { reminder.remindAt = it }
            input.isDismissed?.let { reminder.isDismissed = it }
        }

        return reminderRepository.save(reminder)
    }

    override fun deleteReminder(id: UUID, user: User): Boolean {
        val reminder = reminderRepository.findById(id)
            .orElseThrow{ GraphQLException("Reminder not found") }

        if (reminder.user.id != user.id) {
            throw GraphQLException("You don't have permission to access this reminder")
        }

        if (reminder.type != ReminderType.CUSTOM) {
            throw GraphQLException("You cannot manually delete system-generated reminders. Clear the dates in the Project instead.")
        }

        reminderRepository.delete(reminder)
        return true
    }
}