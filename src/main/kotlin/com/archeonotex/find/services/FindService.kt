package com.archeonotex.find.services

import com.archeonotex.find.dto.AddFindPhotoInput
import com.archeonotex.find.dto.CreateFindInput
import com.archeonotex.find.dto.UpdateFindInput
import com.archeonotex.find.models.Find
import com.archeonotex.find.models.FindPhoto
import com.archeonotex.user.models.User
import java.util.UUID

/**
 * Service responsible for managing archaeological finds and their associated photos.
 * Handles business logic, data persistence, and strict security checks
 * to ensure users can only access and modify data belonging to their projects.
 */
interface FindService {
    /**
     * Retrieves all finds assigned to a specific project.
     * Verifies if the authenticated user is the owner of the project.
     *
     * @param projectId the ID of the project
     * @param user the authenticated user requesting the finds
     * @return a list of [Find] entities belonging to the project
     * @throws graphql.GraphQLException if the project is not found or user lacks permission
     */
    fun getFindsForProject(projectId: UUID, user: User) : List<Find>

    /**
     * Retrieves detailed information about a specific find.
     * Verifies if the authenticated user is the owner of the find.
     *
     * @param id the ID of the find to retrieve
     * @param user the authenticated user requesting the find
     * @return the requested [Find] entity
     * @throws graphql.GraphQLException if the find is not found or user lacks permission
     */
    fun getFind(id: UUID, user: User) : Find

    /**
     * Creates a new archaeological find.
     * Verifies if the authenticated user owns the target project and target note.
     * Also checks for the uniqueness of the find number within the project scope.
     *
     * @param input the data transfer object containing find details, target project ID, and note ID
     * @param user the authenticated user creating the find
     * @return the newly saved [Find] entity
     * @throws graphql.GraphQLException if the project/note is not found, user lacks permission, or find number already exists
     */
    fun createFind(input: CreateFindInput, user: User) : Find

    /**
     * Updates an existing archaeological find using partial update logic.
     * Verifies if the authenticated user is the owner of the find.
     * If the find number is being updated, it ensures the new number is unique within the project.
     *
     * @param id the ID of the find to update
     * @param input the data transfer object containing optional fields to update
     * @param user the authenticated user requesting the update
     * @return the updated [Find] entity
     * @throws graphql.GraphQLException if the find is not found, user lacks permission, or new find number already exists
     */
    fun updateFind(id: UUID, input: UpdateFindInput, user: User) : Find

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
    fun deleteFind(id: UUID, user: User) : Boolean

    /**
     * Attaches a new uploaded photo to a specific find.
     * Verifies if the authenticated user is the owner of the find.
     *
     * @param input the data transfer object containing photo metadata and storage details
     * @param user the authenticated user adding the photo
     * @return the newly saved [FindPhoto] entity
     * @throws graphql.GraphQLException if the find is not found or user lacks permission
     */
    fun addPhotoToFind(input: AddFindPhotoInput, user: User) : FindPhoto

    /**
     * Removes an existing photo from a find.
     * Verifies if the authenticated user is the owner of the find associated with the photo.
     *
     * @param id the ID of the photo to delete
     * @param user the authenticated user requesting the deletion
     * @return true if deletion was successful
     * @throws graphql.GraphQLException if the photo is not found or user lacks permission
     */
    fun deletePhotoFind(id: UUID, user: User) : Boolean

}