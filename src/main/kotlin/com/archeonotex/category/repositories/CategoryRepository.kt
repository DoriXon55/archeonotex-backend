package com.archeonotex.category.repositories

import com.archeonotex.category.models.Category
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface CategoryRepository : JpaRepository<Category, UUID> {
    fun findAllByProjectId(projectId: UUID): List<Category>




}