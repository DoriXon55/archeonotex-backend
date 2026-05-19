package com.archeonotex.find.repositories

import com.archeonotex.find.models.Find
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface FindRepository : JpaRepository<Find, UUID> {
    fun findAllByProjectId(projectId: UUID): List<Find>
    fun findByProjectIdAndFindNumber(projectId: UUID, findNumber: String): Optional<Find>
    fun existsByProjectIdAndFindNumber(projectId: UUID, findNumber: String): Boolean
}