package com.archeonotex.artifacts.services

import com.archeonotex.artifacts.dto.AddArtifactPhotoInput
import com.archeonotex.artifacts.dto.CreateArtifactInput
import com.archeonotex.artifacts.dto.UpdateArtifactInput
import com.archeonotex.artifacts.models.Artifact
import com.archeonotex.artifacts.models.ArtifactPhoto
import com.archeonotex.user.models.User
import java.util.UUID

/**
 * Service responsible for managing archaeological finds and their associated photos.
 * Handles business logic, data persistence, and strict security checks
 * to ensure users can only access and modify data belonging to their projects.
 */
interface ArtifactService {
    /**
     * Retrieves all finds assigned to a specific project.
     * Verifies if the authenticated user is the owner of the project.
     *
     * @param projectId the ID of the project
     * @param user the authenticated user requesting the finds
     * @return a list of [Artifact] entities belonging to the project
     * @throws graphql.GraphQLException if the project is not found or user lacks permission
     */
    fun getArtifactsForProject(projectId: UUID, user: User) : List<Artifact>

    /**
     * Retrieves detailed information about a specific find.
     * Verifies if the authenticated user is the owner of the find.
     *
     * @param id the ID of the find to retrieve
     * @param user the authenticated user requesting the find
     * @return the requested [Artifact] entity
     * @throws graphql.GraphQLException if the find is not found or user lacks permission
     */
    fun getArtifact(id: UUID, user: User) : Artifact

    /**
     * Creates a new archaeological find.
     * Verifies if the authenticated user owns the target project and target note.
     * Also checks for the uniqueness of the find number within the project scope.
     *
     * @param input the data transfer object containing find details, target project ID, and note ID
     * @param user the authenticated user creating the find
     * @return the newly saved [Artifact] entity
     * @throws graphql.GraphQLException if the project/note is not found, user lacks permission, or find number already exists
     */
    fun createArtifact(input: CreateArtifactInput, user: User) : Artifact

    /**
     * Updates an existing archaeological find using partial update logic.
     * Verifies if the authenticated user is the owner of the find.
     * If the find number is being updated, it ensures the new number is unique within the project.
     *
     * @param id the ID of the find to update
     * @param input the data transfer object containing optional fields to update
     * @param user the authenticated user requesting the update
     * @return the updated [Artifact] entity
     * @throws graphql.GraphQLException if the find is not found, user lacks permission, or new find number already exists
     */
    fun updateArtifact(id: UUID, input: UpdateArtifactInput, user: User) : Artifact

    /**
     * Deletes an existing find.
     * Cascades the deletion to all associated photos.
     * Verifies if the authenticated user is the owner of the find.
     *
     * @param id the ID of the find to delete
     * @param user the authenticated user requesting the deletion
     * @return true if deletion was successful
     * @throws graphql.GraphQLException if the find is not found or user lacks permission
     */
    fun deleteArtifact(id: UUID, user: User) : Boolean

    /**
     * Attaches a new uploaded photo to a specific find.
     * Verifies if the authenticated user is the owner of the find.
     *
     * @param input the data transfer object containing photo metadata and storage details
     * @param user the authenticated user adding the photo
     * @return the newly saved [ArtifactPhoto] entity
     * @throws graphql.GraphQLException if the find is not found or user lacks permission
     */
    fun addPhotoToArtifact(input: AddArtifactPhotoInput, user: User) : ArtifactPhoto

    /**
     * Removes an existing photo from a find.
     * Verifies if the authenticated user is the owner of the find associated with the photo.
     *
     * @param id the ID of the photo to delete
     * @param user the authenticated user requesting the deletion
     * @return true if deletion was successful
     * @throws graphql.GraphQLException if the photo is not found or user lacks permission
     */
    fun deletePhotoArtifact(id: UUID, user: User) : Boolean

}