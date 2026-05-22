package com.archeonotex.reminder.services

import com.archeonotex.reminder.dto.CreateReminderInput
import com.archeonotex.reminder.dto.UpdateReminderInput
import com.archeonotex.reminder.models.Reminder
import com.archeonotex.user.models.User
import java.util.UUID


/**
 * Service responsible for managing the hybrid notification system (System vs Custom).
 * Handles business logic, data persistence, and strictly enforces defensive programming
 * to protect system-generated reminders from unauthorized frontend modifications.
 */
interface ReminderService {
    /**
     * Retrieves all reminders (both system-generated and custom) assigned to a specific project.
     * Verifies if the authenticated user is the owner of the project.
     *
     * @param projectId the ID of the project
     * @param user the authenticated user requesting the reminders
     * @return a list of [Reminder] entities belonging to the project
     * @throws graphql.GraphQLException if the project is not found or user lacks permission
     */
    fun getRemindersForProject(projectId: UUID, user: User) : List<Reminder>

    /**
     * Retrieves detailed information about a specific reminder.
     * Verifies if the authenticated user is the owner of the reminder.
     *
     * @param id the ID of the reminder to retrieve
     * @param user the authenticated user requesting the reminder
     * @return the requested [Reminder] entity
     * @throws graphql.GraphQLException if the reminder is not found or user lacks permission
     */
    fun getReminder(id: UUID, user: User) : Reminder

    /**
     * Creates a new custom, user-generated reminder.
     * System-generated reminders (e.g., official deadlines) are managed internally by the backend.
     * Verifies if the authenticated user owns the target project before creation.
     *
     * @param input the data transfer object containing custom reminder details
     * @param user the authenticated user creating the reminder
     * @return the newly saved [Reminder] entity
     * @throws graphql.GraphQLException if the project is not found or user lacks permission
     */
    fun createReminder(input: CreateReminderInput, user: User) : Reminder

    /**
     * Updates an existing reminder using partial update logic.
     * Implements strict defensive checks: custom reminders have full edit rights,
     * whereas system-generated reminders can only have their 'isDismissed' status modified.
     *
     * @param id the ID of the reminder to update
     * @param input the data transfer object containing optional fields to update
     * @param user the authenticated user requesting the update
     * @return the updated [Reminder] entity
     * @throws graphql.GraphQLException if the reminder is not found, user lacks permission, or attempts to illegally modify a system reminder
     */
    fun updateReminder(id: UUID, input: UpdateReminderInput, user: User) : Reminder

    /**
     * Deletes an existing custom reminder.
     * Implements strict defensive checks to prevent the deletion of system-generated reminders.
     * Verifies if the authenticated user is the owner of the reminder.
     *
     * @param id the ID of the reminder to delete
     * @param user the authenticated user requesting the deletion
     * @return true if deletion was successful
     * @throws graphql.GraphQLException if the reminder is not found, user lacks permission, or attempts to delete a system reminder
     */
    fun deleteReminder(id: UUID, user: User) : Boolean

}