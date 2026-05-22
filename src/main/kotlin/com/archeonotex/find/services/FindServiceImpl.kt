package com.archeonotex.find.services

import com.archeonotex.find.dto.AddFindPhotoInput
import com.archeonotex.find.dto.CreateFindInput
import com.archeonotex.find.dto.UpdateFindInput
import com.archeonotex.find.models.Find
import com.archeonotex.find.models.FindPhoto
import com.archeonotex.find.repositories.FindPhotoRepository
import com.archeonotex.find.repositories.FindRepository
import com.archeonotex.note.repositories.NoteRepository
import com.archeonotex.project.repositories.ProjectRepository
import com.archeonotex.user.models.User
import graphql.GraphQLException
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.util.UUID


/**
 * Implementation of [FindService].
 * Interacts with repositories to manage finds, handling authorization
 * and optional relations (like nullable notes).
 */
@Service
@Transactional
class FindServiceImpl (
    private val findPhotoRepository: FindPhotoRepository,
    private val findRepository: FindRepository,
    private val projectRepository: ProjectRepository,
    private val noteRepository: NoteRepository
) : FindService {
    override fun getFindsForProject(
        projectId: UUID,
        user: User
    ): List<Find> {
        val project = projectRepository.findById(projectId)
            .orElseThrow { GraphQLException("Project not found") }

        if (project.user.id != user.id) {
            throw GraphQLException("You can't access this project")
        }

        return findRepository.findAllByProjectId(projectId)
    }

    override fun getFind(id: UUID, user: User): Find {
        val found = findRepository.findById(id)
            .orElseThrow{ GraphQLException("Find not found") }

        if (found.user.id != user.id) {
            throw GraphQLException("You can't access this find")
        }
        return found
    }

    override fun createFind(
        input: CreateFindInput,
        user: User
    ): Find {
        val project = projectRepository.findById(input.projectId)
        .orElseThrow { GraphQLException("Project not found") }

        if (project.user.id != user.id) {
            throw GraphQLException("You can't access this project")
        }

        if (findRepository.existsByProjectIdAndFindNumber(input.projectId, input.findNumber)) {
            throw GraphQLException("Find with number ${input.findNumber} already exists in this project")
        }

        val note = input.noteId?.let { id ->
            val foundNote = noteRepository.findById(id)
                .orElseThrow { GraphQLException("Note not found") }

            if (foundNote.user.id != user.id) {
                throw GraphQLException("You don't have permission to use this note")
            }
            foundNote
        }


        val newFind = Find(
            note = note,
            project = project,
            user = user,
            photos = mutableListOf(),
            findNumber = input.findNumber,
            name = input.name,
            material = input.material,
            dimensions = input.dimensions,
            weight = input.weight,
            conditionState = input.conditionState,
            context = input.context,
            depth = input.depth,
            latitude = input.latitude,
            longitude = input.longitude,
            aiDescription = input.aiDescription,
            aiAnalyzedAt = input.aiAnalyzedAt,
            recordedAt = input.recordedAt,
        )

        return findRepository.save(newFind)
    }

    override fun updateFind(
        id: UUID,
        input: UpdateFindInput,
        user: User
    ): Find {
        val find = findRepository.findById(id)
            .orElseThrow { GraphQLException("Find not found") }

        if (find.user.id != user.id) {
            throw GraphQLException("You don't have permission to update this find")
        }

        input.noteId?.let { noteId ->
            val note = noteRepository.findById(noteId)
                .orElseThrow { GraphQLException("Note not found") }

            if (note.user.id != user.id) {
                throw GraphQLException("You don't have permission to use this note")
            }
            find.note = note
        }

        input.findNumber?.let { newNumber ->
            if (newNumber != find.findNumber) {
                if (findRepository.existsByProjectIdAndFindNumber(find.project.id!!, newNumber)) {
                    throw GraphQLException("Find with number $newNumber already exists in this project")
                }
                find.findNumber = newNumber
            }
        }

        input.name?.let { find.name = it }
        input.material?.let { find.material = it }
        input.dimensions?.let { find.dimensions = it }
        input.weight?.let { find.weight = it }
        input.conditionState?.let { find.conditionState = it }
        input.context?.let { find.context = it }
        input.depth?.let { find.depth = it }
        input.latitude?.let { find.latitude = it }
        input.longitude?.let { find.longitude = it }
        input.aiDescription?.let { find.aiDescription = it }
        input.aiAnalyzedAt?.let { find.aiAnalyzedAt = it }
        input.recordedAt?.let { find.recordedAt = it }

        return findRepository.save(find)
    }

    override fun deleteFind(id: UUID, user: User): Boolean {
        val found = findRepository.findById(id)
            .orElseThrow { GraphQLException("Find not found") }

        if (found.user.id != user.id) {
            throw GraphQLException("You can't access this project")
        }

        findRepository.delete(found)

        return true
    }

    override fun addPhotoToFind(
        input: AddFindPhotoInput,
        user: User
    ): FindPhoto {
        val find = findRepository.findById(input.findId)
            .orElseThrow { GraphQLException("Find not found") }

        if (find.user.id != user.id) {
            throw GraphQLException("You don't have permission to add photos to this find")
        }

        val photo = FindPhoto(
            find = find,
            storageKey = input.storageKey,
            fileName = input.fileName,
            fileSize = input.fileSize,
            mimeType = input.mimeType
        )

        return findPhotoRepository.save(photo)
    }

    override fun deletePhotoFind(id: UUID, user: User): Boolean {
        val photo = findPhotoRepository.findById(id)
            .orElseThrow { GraphQLException("Photo not found") }

        if (photo.find.user.id != user.id) {
            throw GraphQLException("You don't have permission to delete this photo")
        }

        findPhotoRepository.delete(photo)
        return true
    }
}