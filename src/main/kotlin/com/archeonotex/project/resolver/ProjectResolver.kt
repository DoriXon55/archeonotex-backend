package com.archeonotex.project.resolver

import com.archeonotex.project.dto.CreateProjectInput
import com.archeonotex.project.models.Project
import com.archeonotex.project.services.ProjectService
import com.archeonotex.auth.config.UserPrincipal
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.stereotype.Controller


@Controller
class ProjectResolver(
    private val projectService: ProjectService
) {
    @MutationMapping
    fun createProject(
        @Argument input: CreateProjectInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Project {
        return projectService.createProject(input, principal.user)
    }
}