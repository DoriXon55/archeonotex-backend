package com.archeonotex.project.services

import com.archeonotex.project.dto.CreateProjectInput
import com.archeonotex.project.models.Project
import com.archeonotex.project.repositories.ProjectRepository
import com.archeonotex.user.models.User
import com.archeonotex.user.repositories.UserRepository
import graphql.GraphQLException
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.util.UUID

@Service
@Transactional
class ProjectServiceImpl(
    private val projectRepository: ProjectRepository,
    private val userRepository: UserRepository
) {

    fun findAllByUserId(userId: UUID): List<Project> {
        if (userRepository.existsById(userId)) {
            return projectRepository.findAllByUserId(userId)
        } else {
            throw GraphQLException("User doesn't exist")
        }
    }


    fun createProject(input: CreateProjectInput, user: User): Project {
        val project = Project(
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
            syncStatus = input.syncStatus,
        )

        return projectRepository.save(project)

    }



}