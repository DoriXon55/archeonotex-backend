package com.archeonotex.note.repositories

import com.archeonotex.note.models.NotePhoto
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface NotePhotoRepository : JpaRepository<NotePhoto, UUID> {
    fun findAllByNoteId(noteId: UUID): List<NotePhoto>
}