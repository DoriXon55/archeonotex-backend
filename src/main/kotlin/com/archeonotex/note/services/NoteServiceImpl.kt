package com.archeonotex.note.services

import com.archeonotex.category.repositories.CategoryRepository
import com.archeonotex.common.extensions.findChecked
import com.archeonotex.common.extensions.findOwnedBy
import com.archeonotex.note.dto.AddPhotoInput
import com.archeonotex.note.dto.CreateNoteInput
import com.archeonotex.note.dto.UpdateNoteInput
import com.archeonotex.note.models.Note
import com.archeonotex.note.models.NotePhoto
import com.archeonotex.note.repositories.NotePhotoRepository
import com.archeonotex.note.repositories.NoteRepository
import com.archeonotex.project.repositories.ProjectRepository
import com.archeonotex.user.models.User
import graphql.GraphQLException
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.util.UUID



/**
 * Implementation of [NoteService].
 * Orchestrates interactions between [NoteRepository], [ProjectRepository],
 * [CategoryRepository], and [NotePhotoRepository].
 * Handles mapping of many-to-many relationships (tags) and one-to-many (photos).
 */
@Service
@Transactional
class NoteServiceImpl(
    private val noteRepository: NoteRepository,
    private val projectRepository: ProjectRepository,
    private val categoryRepository: CategoryRepository,
    private val notePhotoRepository : NotePhotoRepository
) : NoteService {
    override fun getNotesForProject(
        projectId: UUID,
        user: User
    ): List<Note> {
        projectRepository.findOwnedBy(projectId, user, "Project")

        return noteRepository.findAllByProjectId(projectId)
    }
    override fun createNote(
        input: CreateNoteInput,
        user: User
    ): Note {
        val project = projectRepository.findOwnedBy(input.projectId, user, "Project")
        val categories = categoryRepository.findAllById(input.categoryIds).toMutableSet()

        val createNote = Note(
            user = user,
            project = project,
            photos = mutableListOf(),
            categories = categories,
            title = input.title,
            content = input.content,
            latitude = input.latitude,
            longitude = input.longitude,
            altitude = input.altitude,
            recordedAt = input.recordedAt ?: LocalDateTime.now(),
            aiDescription = input.aiDescription,
            aiAnalyzedAt = input.aiAnalyzedAt,
        )

        return noteRepository.save(createNote)
    }

    override fun deleteNote(id: UUID, user: User): Boolean {
        val note = noteRepository.findOwnedBy(id, user, "Note")

        noteRepository.delete(note)
        return true
    }

    override fun updateNote(
        id: UUID,
        input: UpdateNoteInput,
        user: User
    ): Note {
        val note = noteRepository.findOwnedBy(id, user, "Note")

        input.title?.let { note.title = it }
        input.content?.let { note.content = it }
        input.latitude?.let { note.latitude = it }
        input.longitude?.let { note.longitude = it }
        input.altitude?.let { note.altitude = it }
        input.recordedAt?.let { note.recordedAt = it }
        input.recordedAt?.let { note.recordedAt = it }


        input.categoryIds?.let  { ids ->
            note.categories = categoryRepository.findAllById(ids).toMutableSet()
        }

        return noteRepository.save(note)

    }

    override fun addPhotoToNote(
        input: AddPhotoInput,
        user: User
    ): NotePhoto {
        val note = noteRepository.findOwnedBy(input.noteId, user, "Note")

        val photo = NotePhoto(
            note = note,
            fileId =  input.storageKey,
            fileName = input.fileName,
            fileSize = input.fileSize,
            mimeType = input.mimeType,
        )

        return notePhotoRepository.save(photo)

    }

    override fun deletePhoto(id: UUID, user: User): Boolean {
        val photo = notePhotoRepository.findChecked(id, "Photo")
        {
            it.note.user.id == user.id
        }

        notePhotoRepository.delete(photo)
        return true
    }
}