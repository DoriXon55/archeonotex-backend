package com.archeonotex.project.resolver

import com.archeonotex.project.dto.CreateProjectInput
import com.archeonotex.project.models.Project
import com.archeonotex.project.services.ProjectService
import com.archeonotex.auth.config.UserPrincipal
import com.archeonotex.project.dto.UpdateProjectInput
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.stereotype.Controller
import java.util.UUID

/**
 * GraphQL Controller (Resolver) for [Project] entity.
 * Exposes queries and mutations for the mobile application.
 * Uses [@AuthenticationPrincipal] to securely inject the currently logged-in user
 * without exposing sensitive security logic to the GraphQL schema.
 *
 * @property projectService the service handling core business logic for projects
 */
@Controller
class ProjectResolver(
    private val projectService: ProjectService
) {

    /**
     * Creates a new archaeological project.
     */
    @MutationMapping
    fun createProject(
        @Argument input: CreateProjectInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Project {
        return projectService.createProject(input, principal.user)
    }

    /**
     * Updates an existing project.
     * Client only needs to send fields that actually changed (partial update).
     */
    @MutationMapping
    fun updateProject(
        @Argument id: UUID,
        @Argument input: UpdateProjectInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Project {
        return projectService.updateProject(id, input, principal.user)
    }

    /**
     * Deletes a project by its ID.
     * Returns true if deletion was successful.
     */
    @MutationMapping
    fun deleteProject(
        @Argument id: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Boolean{
       return projectService.deleteProject(id, principal.user)
    }

    /**
     * Retrieves a specific project by its ID.
     */
    @QueryMapping
    fun getProjectById(
        @Argument id: UUID,
                       @AuthenticationPrincipal principal: UserPrincipal
                       ): Project? {
        return projectService.getProjectById(id, principal.user)
    }

    /**
     * Retrieves all projects owned by the currently authenticated user.
     */
    @QueryMapping
    fun findAllByUserId(
        @AuthenticationPrincipal principal: UserPrincipal
    ): List<Project> {
        return projectService.findAllByUserId(principal.user.id!!)
    }




}