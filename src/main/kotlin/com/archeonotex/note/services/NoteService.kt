package com.archeonotex.note.services

import com.archeonotex.note.dto.AddPhotoInput
import com.archeonotex.note.dto.CreateNoteInput
import com.archeonotex.note.dto.UpdateNoteInput
import com.archeonotex.note.models.Note
import com.archeonotex.note.models.NotePhoto
import com.archeonotex.user.models.User
import java.util.UUID

/**
 * Service responsible for managing archaeological notes.
 * Handles core business logic, tagging (categories), photo management,
 * and enforces strict Zero Trust security policies to ensure users
 * can only access and modify data within their own projects.
 */
interface NoteService {
    /**
     * Retrieves all notes associated with a specific project.
     * Verifies if the authenticated user is the owner of the project.
     *
     * @param projectId the ID of the project
     * @param user the authenticated user requesting the notes
     * @return a list of [Note] entities belonging to the project
     * @throws graphql.GraphQLException if the project is not found or user lacks permission
     */
    fun getNotesForProject(projectId: UUID, user: User) : List<Note>

    /**
     * Creates a new note and assigns it to a project.
     * Links the specified categories (tags) to the newly created note.
     * Verifies if the authenticated user owns the target project.
     *
     * @param input the data transfer object containing note details and category IDs
     * @param user the authenticated user creating the note
     * @return the newly saved [Note] entity
     * @throws graphql.GraphQLException if the project is not found or user lacks permission
     */
    fun createNote(input: CreateNoteInput, user: User) : Note

    /**
     * Deletes an existing note.
     * Verifies if the authenticated user is the actual owner of the note.
     *
     * @param id the ID of the note to delete
     * @param user the authenticated user requesting the deletion
     * @return true if deletion was successful
     * @throws graphql.GraphQLException if the note is not found or user lacks permission
     */
    fun deleteNote(id: UUID, user: User) : Boolean

    /**
     * Updates an existing note using partial update logic (only non-null fields are updated).
     * Overwrites the associated categories if a new list of IDs is provided.
     * Verifies if the authenticated user is the actual owner of the note.
     *
     * @param id the ID of the note to update
     * @param input the data transfer object containing optional fields to update
     * @param user the authenticated user requesting the update
     * @return the updated [Note] entity
     * @throws graphql.GraphQLException if the note is not found or user lacks permission
     */
    fun updateNote(id: UUID, input: UpdateNoteInput, user: User) : Note

    /**
     * Associates metadata of an uploaded photo with a specific note.
     * The physical file must be uploaded to the cloud storage beforehand.
     * Verifies if the authenticated user owns the target note.
     *
     * @param input the data containing file metadata (size, mime type, storage key)
     * @param user the authenticated user adding the photo
     * @return the newly saved [NotePhoto] entity
     * @throws graphql.GraphQLException if the note is not found or user lacks permission
     */
    fun addPhotoToNote(input: AddPhotoInput, user: User) : NotePhoto

    /**
     * Deletes a photo record from the database.
     * Verifies ownership by navigating through the note relationship (Photo -> Note -> User).
     *
     * @param id the ID of the photo record to delete
     * @param user the authenticated user requesting the deletion
     * @return true if deletion was successful
     * @throws graphql.GraphQLException if the photo is not found or user lacks permission
     */
    fun deletePhoto(id: UUID, user: User) : Boolean
}