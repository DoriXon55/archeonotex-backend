package com.archeonotex.find

import com.archeonotex.category.Category
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface FindRepository : JpaRepository<Find, UUID> {
    fun findByName(name: String): Optional<Find>
    fun findByNameAndFindNumber(name: String?, findNumber: Int): Optional<Find>
    fun findByFindNumber(findNumber: Int): Optional<Find>
    fun getFindsByProjectId(projectId: UUID): Optional<Find>
}