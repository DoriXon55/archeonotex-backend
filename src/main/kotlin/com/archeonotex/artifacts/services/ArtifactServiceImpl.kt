package com.archeonotex.artifacts.services

import com.archeonotex.common.extensions.findChecked
import com.archeonotex.common.extensions.findOwnedBy
import com.archeonotex.artifacts.dto.AddArtifactPhotoInput
import com.archeonotex.artifacts.dto.CreateArtifactInput
import com.archeonotex.artifacts.dto.UpdateArtifactInput
import com.archeonotex.artifacts.models.Artifact
import com.archeonotex.artifacts.models.ArtifactPhoto
import com.archeonotex.artifacts.repositories.ArtifactPhotoRepository
import com.archeonotex.artifacts.repositories.ArtifactRepository
import com.archeonotex.note.repositories.NoteRepository
import com.archeonotex.project.repositories.ProjectRepository
import com.archeonotex.user.models.User
import graphql.GraphQLException
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.util.UUID


/**
 * Implementation of [ArtifactService].
 * Interacts with repositories to manage finds, handling authorization
 * and optional relations (like nullable notes).
 */
@Service
@Transactional
class ArtifactServiceImpl (
    private val artifactPhotoRepository: ArtifactPhotoRepository,
    private val findRepository: ArtifactRepository,
    private val projectRepository: ProjectRepository,
    private val noteRepository: NoteRepository
) : ArtifactService {
    override fun getArtifactsForProject(
        projectId: UUID,
        user: User
    ): List<Artifact> {
        projectRepository.findOwnedBy(projectId, user, "Project")

        return findRepository.findAllByProjectId(projectId)
    }

    override fun getArtifact(id: UUID, user: User): Artifact {
        val found = findRepository.findOwnedBy(id, user, "Find")
        return found
    }

    override fun createArtifact(
        input: CreateArtifactInput,
        user: User
    ): Artifact {
        val project = projectRepository.findOwnedBy(input.projectId, user, "Project")

        if (findRepository.existsByProjectIdAndFindNumber(input.projectId, input.findNumber)) {
            throw GraphQLException("Find with number ${input.findNumber} already exists in this project")
        }

        val note = input.noteId?.let { id ->
            val foundNote = noteRepository.findOwnedBy(id, user, "Note")
            foundNote
        }


        val newArtifact = Artifact(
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
            createdAt = input.createdAt,
            recordedAt = input.recordedAt,

        )

        return findRepository.save(newArtifact)
    }

    override fun updateArtifact(
        id: UUID,
        input: UpdateArtifactInput,
        user: User
    ): Artifact {
        val find = findRepository.findOwnedBy(id, user, "Find")

        input.noteId?.let { noteId ->
            val note = noteRepository.findOwnedBy(input.noteId, user, "Note")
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
        input.recordedAt?.let { find.recordedAt = it }

        return findRepository.save(find)
    }

    override fun deleteArtifact(id: UUID, user: User): Boolean {
        val found = findRepository.findOwnedBy(id, user, "Find")

        findRepository.delete(found)

        return true
    }

    override fun addPhotoToArtifact(
        input: AddArtifactPhotoInput,
        user: User
    ): ArtifactPhoto {
        val find = findRepository.findOwnedBy(input.findId, user, "Find")

        val photo = ArtifactPhoto(
            artifact = find,
            fileId = input.storageKey,
            fileName = input.fileName,
            fileSize = input.fileSize,
            mimeType = input.mimeType,
            createdAt = input.createdAt
        )

        return artifactPhotoRepository.save(photo)
    }

    override fun deletePhotoArtifact(id: UUID, user: User): Boolean {
        val photo = artifactPhotoRepository.findChecked(id, "Photo")
        {
            it.artifact.user.id == user.id
        }

        artifactPhotoRepository.delete(photo)
        return true
    }
}