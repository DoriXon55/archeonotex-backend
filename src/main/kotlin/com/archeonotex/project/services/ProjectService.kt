package com.archeonotex.project.services

import com.archeonotex.project.dto.CreateProjectInput
import com.archeonotex.project.dto.UpdateProjectInput
import com.archeonotex.project.models.Project
import com.archeonotex.user.models.User
import java.util.UUID

interface ProjectService
{
    fun findAllByUserId(userId: UUID): List<Project>
    fun createProject(project: CreateProjectInput, user: User): Project
    fun deleteProject(projectId: UUID)
    fun updateProject(project: UpdateProjectInput): Project
    fun getProjectById(projectId: UUID): Project
}