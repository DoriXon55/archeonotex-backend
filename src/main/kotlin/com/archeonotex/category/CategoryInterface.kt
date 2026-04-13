package com.archeonotex.category

import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface CategoryInterface : JpaRepository<Category, UUID> {
    fun findByProjectId(projectId: UUID): Optional<Category>
    fun findByCategoryId(id: UUID): Optional<Category>
}