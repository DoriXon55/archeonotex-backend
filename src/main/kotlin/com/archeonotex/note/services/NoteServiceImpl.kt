package com.archeonotex.note.services

import com.archeonotex.category.models.Category
import com.archeonotex.category.repositories.CategoryRepository
import com.archeonotex.note.dto.AddPhotoInput
import com.archeonotex.note.dto.CreateNoteInput
import com.archeonotex.note.dto.UpdateNoteInput
import com.archeonotex.note.models.Note
import com.archeonotex.note.models.NotePhoto
import com.archeonotex.note.repositories.NoteRepository
import com.archeonotex.project.repositories.ProjectRepository
import com.archeonotex.user.models.User
import graphql.GraphQLException
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.util.UUID

@Service
@Transactional
class NoteServiceImpl(
    private val noteRepository: NoteRepository,
    private val projectRepository: ProjectRepository,
    private val categoryRepository: CategoryRepository,
) : NoteService {
    override fun getNotesForProject(
        projectId: UUID,
        user: User
    ): List<Note> {
        val project = projectRepository.findById(projectId)
            .orElseThrow {
                GraphQLException("Project not found")
            }

        if (project.user.id == user.id) {
            throw GraphQLException("You don't have permission to access this project's notes")
        }

        return noteRepository.findAllByProjectId(projectId)
    }
    override fun createNote(
        input: CreateNoteInput,
        user: User
    ): Note {
        val project = projectRepository.findById(input.projectId)
            .orElseThrow { GraphQLException("Project not found") }

        if (project.user.id == user.id ) {
            throw GraphQLException("You don't have permission to add notes to this project")
        }

        val categories: MutableSet<Category> = categoryRepository.findAllByProjectId(input.projectId).toMutableSet()

        val createNote = Note(
            user = user,
            project = project,
            // TODO PHOTOS
            categories = categories,
            title = input.title,
            content = input.content,
            latitude = input.latitude,
            longitude = input.longitude,
            altitude = input.altitude,
            recordedAt = input.recordedAt,
            aiDescription = input.aiDescription,
            aiAnalyzedAt = input.aiAnalyzedAt,
        )

        return noteRepository.save(createNote)
    }

    override fun deleteNote(id: UUID, user: User): Boolean {
        val note = noteRepository.findById(id)
            .orElseThrow { GraphQLException("Note not found") }

        if (note.user.id == user.id) {
            throw GraphQLException("You don't have permission to delete notes")
        }

        noteRepository.delete(note)
        return true
    }

    override fun updateNote(
        id: UUID,
        input: UpdateNoteInput,
        user: User
    ): Note {
        val note = noteRepository.findById(id)
        .orElseThrow { GraphQLException("Note not found") }

        if (note.user.id == user.id) {
            throw GraphQLException("You don't have permission to update notes")
        }

        input.title?.let { note.title = it }
        input.content?.let { note.content = it }
        input.latitude?.let { note.latitude = it }
        input.longitude?.let { note.longitude = it }
        input.altitude?.let { note.altitude = it }
        input.recordedAt?.let { note.recordedAt = it }
        input.recordedAt ?: note.recordedAt
        input.aiDescription?.let { note.aiDescription = it }
        input.aiAnalyzedAt?.let { note.aiAnalyzedAt = it }

        return noteRepository.save(note)

    }

    override fun addPhotoToNote(
        input: AddPhotoInput,
        user: User
    ): NotePhoto {
        TODO("Not yet implemented")
    }

    override fun deletePhoto(id: UUID, user: User): Boolean {
        TODO("Not yet implemented")
    }
}