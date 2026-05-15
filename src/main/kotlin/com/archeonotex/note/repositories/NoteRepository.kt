package com.archeonotex.note.repositories

import com.archeonotex.note.models.Note
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface NoteRepository : JpaRepository<Note, UUID> {
    fun findAllByCategoriesId(categoryId: UUID): List<Note>
    fun findAllByProjectId(projectId: UUID): List<Note>
}