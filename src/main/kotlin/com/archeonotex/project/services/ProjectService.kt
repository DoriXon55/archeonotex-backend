package com.archeonotex.project.services

import com.archeonotex.project.dto.CreateProjectInput
import com.archeonotex.project.dto.UpdateProjectInput
import com.archeonotex.project.models.Project
import com.archeonotex.user.models.User
import java.util.UUID
/**
 * Service responsible for managing archaeological projects.
 * Handles business logic, data persistence, and security checks (ownership validation).
 */
interface ProjectService
{

    /**
     * Retrieves all projects belonging to a specific user.
     *
     * @param userId the ID of the user whose projects are being fetched
     * @return a list of [Project] entities owned by the user
     */
    fun findAllByUserId(userId: UUID): List<Project>

    /**
     * Creates a new project and assigns it to the currently authenticated user.
     * The project is automatically marked with [SyncStatus.SYNCED].
     *
     * @param input the data transfer object containing project details
     * @param user the authenticated user creating the project
     * @return the newly saved [Project] entity
     */
    fun createProject(input: CreateProjectInput, user: User): Project

    /**
     * Deletes an existing project.
     * Verifies if the authenticated user is the actual owner of the project before deletion.
     *
     * @param projectId the ID of the project to delete
     * @param user the authenticated user requesting the deletion
     * @throws graphql.GraphQLException if the project is not found or user lacks permission
     */
    fun deleteProject(projectId: UUID, user: User) : Boolean

    /**
     * Updates an existing project using partial update logic (only non-null fields are updated).
     * Verifies if the authenticated user is the actual owner of the project.
     *
     * @param projectId the ID of the project to update
     * @param input the data transfer object containing optional fields to update
     * @param user the authenticated user requesting the update
     * @return the updated [Project] entity
     * @throws graphql.GraphQLException if the project is not found or user lacks permission
     */
    fun updateProject(projectId: UUID, input: UpdateProjectInput, user: User): Project


    /**
     * Retrieves a single project by its ID.
     * Verifies if the authenticated user is the actual owner of the project.
     *
     * @param projectId the ID of the project to retrieve
     * @param user the authenticated user requesting the project
     * @return the requested [Project] entity
     * @throws graphql.GraphQLException if the project is not found or user lacks permission
     */
    fun getProjectById(projectId: UUID, user: User): Project
}