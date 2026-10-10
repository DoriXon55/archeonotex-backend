package com.archeonotex.artifacts.services

import com.archeonotex.artifacts.dto.AddArtifactPhotoInput
import com.archeonotex.artifacts.dto.CreateArtifactInput
import com.archeonotex.artifacts.dto.UpdateArtifactInput
import com.archeonotex.artifacts.models.Artifact
import com.archeonotex.artifacts.models.ArtifactPhoto
import com.archeonotex.artifacts.repositories.ArtifactPhotoRepository
import com.archeonotex.artifacts.repositories.ArtifactRepository
import com.archeonotex.common.extensions.findChecked
import com.archeonotex.common.extensions.findOwnedBy
import com.archeonotex.note.repositories.NoteRepository
import com.archeonotex.project.repositories.ProjectRepository
import com.archeonotex.user.models.User
import graphql.GraphQLException
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.util.UUID


/**
 * Implementation of [ArtifactService].
 * Interacts with repositories to manage artifacts, handling authorization
 * and optional relations (like nullable notes).
 */
@Service
@Transactional
class ArtifactServiceImpl (
    private val artifactPhotoRepository: ArtifactPhotoRepository,
    private val artifactRepository: ArtifactRepository,
    private val projectRepository: ProjectRepository,
    private val noteRepository: NoteRepository
) : ArtifactService {
    override fun getArtifactsForProject(
        projectId: UUID,
        user: User
    ): List<Artifact> {
        projectRepository.findOwnedBy(projectId, user, "Project")

        return artifactRepository.findAllByProjectId(projectId)
    }

    override fun getArtifact(id: UUID, user: User): Artifact {
        val found = artifactRepository.findOwnedBy(id, user, "artifact")
        return found
    }

    override fun createArtifact(
        input: CreateArtifactInput,
        user: User
    ): Artifact {
        val project = projectRepository.findOwnedBy(input.projectId, user, "Project")

        if (artifactRepository.existsByProjectIdAndArtifactNumber(input.projectId, input.artifactNumber)) {
            throw GraphQLException("artifact with number ${input.artifactNumber} already exists in this project")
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
            artifactNumber = input.artifactNumber,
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

        return artifactRepository.save(newArtifact)
    }

    override fun updateArtifact(
        id: UUID,
        input: UpdateArtifactInput,
        user: User
    ): Artifact {
        val artifact = artifactRepository.findOwnedBy(id, user, "artifact")

        input.noteId?.let { noteId ->
            val note = noteRepository.findOwnedBy(input.noteId, user, "Note")
            artifact.note = note
        }

        input.artifactNumber?.let { newNumber ->
            if (newNumber != artifact.artifactNumber) {
                if (artifactRepository.existsByProjectIdAndArtifactNumber(artifact.project.id!!, newNumber)) {
                    throw GraphQLException("artifact with number $newNumber already exists in this project")
                }
                artifact.artifactNumber = newNumber
            }
        }

        input.name?.let { artifact.name = it }
        input.material?.let { artifact.material = it }
        input.dimensions?.let { artifact.dimensions = it }
        input.weight?.let { artifact.weight = it }
        input.conditionState?.let { artifact.conditionState = it }
        input.context?.let { artifact.context = it }
        input.depth?.let { artifact.depth = it }
        input.latitude?.let { artifact.latitude = it }
        input.longitude?.let { artifact.longitude = it }
        input.recordedAt?.let { artifact.recordedAt = it }

        return artifactRepository.save(artifact)
    }

    override fun deleteArtifact(id: UUID, user: User): Boolean {
        val found = artifactRepository.findOwnedBy(id, user, "artifact")

        artifactRepository.delete(found)

        return true
    }

    override fun addPhotoToArtifact(
        input: AddArtifactPhotoInput,
        user: User
    ): ArtifactPhoto {
        val artifact = artifactRepository.findOwnedBy(input.artifactId, user, "artifact")

        val photo = ArtifactPhoto(
            artifact = artifact,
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