package com.archeonotex.project.services

import com.archeonotex.common.enums.ReminderType
import com.archeonotex.common.enums.SyncStatus
import com.archeonotex.project.dto.CreateProjectInput
import com.archeonotex.project.dto.UpdateProjectInput
import com.archeonotex.project.models.Project
import com.archeonotex.project.repositories.ProjectRepository
import com.archeonotex.reminder.models.Reminder
import com.archeonotex.reminder.repositories.ReminderRepository
import com.archeonotex.user.models.User
import graphql.GraphQLException
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.util.UUID



/**
 * Implementation of [ProjectService].
 * Interacts with [ProjectRepository] for database operations and ensures
 * that users can only modify or access their own projects.
 *
 * @property projectRepository for persisting and retrieving project entities
 */
@Service
@Transactional
class ProjectServiceImpl(
    private val projectRepository: ProjectRepository,
    private val reminderRepository: ReminderRepository
) : ProjectService {

    override fun findAllByUserId(userId: UUID): List<Project> {
        return projectRepository.findAllByUserId(userId)
    }


    override fun createProject(input: CreateProjectInput, user: User): Project {
        val createProject = Project(
            name = input.name,
            description = input.description,
            user = user,
            azpNumber = input.azpNumber,
            permitNumber = input.permitNumber,
            permitIssuedAt = input.permitIssuedAt,
            permitExpiresAt = input.permitExpiresAt,
            reportDeadlineAt = input.reportDeadlineAt,
            latitude = input.latitude,
            longitude = input.longitude,
            locationName = input.locationName,
            syncStatus = SyncStatus.SYNCED,
        )

        val savedProject = projectRepository.save(createProject)
        syncSystemReminders(savedProject)
        return savedProject
    }

    override fun deleteProject(projectId: UUID, user: User) : Boolean{
        val project = projectRepository.findById(projectId)
            .orElseThrow { GraphQLException("Project not found") }

        if (project.user.id != user.id) {
            throw GraphQLException("You don't have permission to delete this project")
        }

        projectRepository.delete(project)
        return true
    }

    @Transactional
    override fun updateProject(projectId: UUID, input: UpdateProjectInput, user: User): Project {
        val project = projectRepository.findById(projectId)
            .orElseThrow { GraphQLException("Project not found") }

        if (project.user.id != user.id) {
            throw GraphQLException("You don't have permission to update this project")
        }


        input.name?.let { project.name = it }

        input.description?.let { project.description = it }
        input.azpNumber?.let { project.azpNumber = it }
        input.permitNumber?.let { project.permitNumber = it }
        input.permitIssuedAt?.let { project.permitIssuedAt = it }
        input.permitExpiresAt?.let { project.permitExpiresAt = it }
        input.reportDeadlineAt?.let { project.reportDeadlineAt = it }
        input.latitude?.let { project.latitude = it }
        input.longitude?.let { project.longitude = it }
        input.locationName?.let { project.locationName = it }

        project.syncStatus = SyncStatus.SYNCED

        val updatedProject = projectRepository.save(project)
        syncSystemReminders(updatedProject)
        return updatedProject
    }

    override fun getProjectById(projectId: UUID, user: User): Project {
        val project = projectRepository.findById(projectId)
            .orElseThrow { GraphQLException("Project not found") }

        if (project.user.id != user.id) {
            throw GraphQLException("You don't have permission to view this project")
        }

        return project
    }


    private fun syncSystemReminders(project: Project) {
        reminderRepository.deleteByProjectIdAndTypeIn(
            project.id!!,
            listOf(ReminderType.PERMIT_EXPIRY, ReminderType.REPORT_DEADLINE)
        )

        val remindersToSave = mutableListOf<Reminder>()
        val intervals = listOf(30, 14, 3)

        project.permitExpiresAt?.let {
            expiresAt -> intervals.forEach {
                days -> remindersToSave.add(
                    Reminder(
                        project = project,
                        user = project.user,
                        title = "Wygasa pozwolenie (za $days dni)!",
                        description = "Pozwolenia dla wykopaliska ${project.name} wygasa $expiresAt",
                        type = ReminderType.PERMIT_EXPIRY,
                        remindAt = expiresAt.minusDays(days.toLong()),
                        daysBefore = days
                    )
                )
        }
        }

        project.reportDeadlineAt?.let {
            reportDeadline -> intervals.forEach {
                days -> remindersToSave.add(
                    Reminder(
                        project = project,
                        user = project.user,
                        title = "Termin sprawozdania (za $days dni)!",
                        description = "Termin oddania sprawozdania dla ${project.name} to $reportDeadline",
                        type = ReminderType.REPORT_DEADLINE,
                        remindAt = reportDeadline.minusDays(days.toLong()),
                        daysBefore = days
                    )
                )
        }
        }
        if (remindersToSave.isNotEmpty()) {
            reminderRepository.saveAll(remindersToSave)
        }


    }


}