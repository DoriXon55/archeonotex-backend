package com.archeonotex.project.services

import com.archeonotex.common.enums.SyncStatus
import com.archeonotex.project.dto.CreateProjectInput
import com.archeonotex.project.dto.UpdateProjectInput
import com.archeonotex.project.models.Project
import com.archeonotex.project.repositories.ProjectRepository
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
    private val projectRepository: ProjectRepository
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
            latitude = input.latitude,
            longitude = input.longitude,
            locationName = input.locationName,
            syncStatus = SyncStatus.SYNCED,
        )

        return projectRepository.save(createProject)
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
        input.latitude?.let { project.latitude = it }
        input.longitude?.let { project.longitude = it }
        input.locationName?.let { project.locationName = it }

        input.syncStatus?.let { project.syncStatus = it }

        return projectRepository.save(project)
    }

    override fun getProjectById(projectId: UUID, user: User): Project {
        val project = projectRepository.findById(projectId)
            .orElseThrow { GraphQLException("Project not found") }

        if (project.user.id != user.id) {
            throw GraphQLException("You don't have permission to view this project")
        }

        return project
    }

}