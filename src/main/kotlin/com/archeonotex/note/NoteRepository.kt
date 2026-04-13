package com.archeonotex.note

import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface NoteRepository : JpaRepository<Note, UUID> {
    fun findByNoteId(noteId: UUID): Optional<Note>
    fun getNotesByCategoryId(categoryId: UUID): List<Note>
    fun getNotesByProjectId(projectId: UUID): List<Note>
}