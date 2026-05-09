package com.archeonotex.project.repositories

import com.archeonotex.project.models.Project
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID


@Repository
interface ProjectRepository : JpaRepository<Project, UUID> {
    fun findAllByUserId(userId: UUID): List<Project>
}