package com.archeonotex.note.resolver

import com.archeonotex.auth.config.UserPrincipal
import com.archeonotex.note.dto.AddPhotoInput
import com.archeonotex.note.dto.CreateNoteInput
import com.archeonotex.note.dto.UpdateNoteInput
import com.archeonotex.note.models.Note
import com.archeonotex.note.models.NotePhoto
import com.archeonotex.note.services.NoteService
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.stereotype.Controller
import java.util.UUID



/**
 * GraphQL Controller (Resolver) for [Note] and [NotePhoto] entities.
 * Exposes queries and mutations for the mobile application to manage excavation notes.
 * Utilizes [@AuthenticationPrincipal] to securely extract the authenticated user.
 * * Note: Photo uploads follow an asynchronous pattern. The mobile client must
 * upload the binary file to cloud storage first, then call [addPhotoToNote]
 * with the resulting storage key.
 */
@Controller
class NoteResolver(
    private val noteService: NoteService
) {
    /**
     * Retrieves a list of all notes for a given project.
     */
    @QueryMapping
    fun getNotesForProject(
        @Argument projectId: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : List<Note>
    {
        return noteService.getNotesForProject(projectId, principal.user)
    }

    /**
     * Creates a new note with associated tags (categories).
     */
    @MutationMapping
    fun createNote(
        @Argument input: CreateNoteInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Note{
        return noteService.createNote(input, principal.user)
    }

    /**
     * Updates an existing note and its associated tags. Supports partial updates.
     */
    @MutationMapping
    fun updateNote(
        @Argument id: UUID,
        @Argument input: UpdateNoteInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Note {
        return noteService.updateNote(id, input, principal.user)
    }

    /**
     * Deletes a note by its ID.
     */
    @MutationMapping
    fun deleteNote(
        @Argument id: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Boolean {
        return noteService.deleteNote(id, principal.user)
    }

    /**
     * Attaches an uploaded photo's metadata to an existing note.
     */
    @MutationMapping
    fun addPhotoToNote(
        @Argument input: AddPhotoInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : NotePhoto {
        return noteService.addPhotoToNote(input, principal.user)
    }

    /**
     * Removes a photo record from a note.
     */
    @MutationMapping
    fun deletePhoto(
        @Argument id: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Boolean{
        return noteService.deletePhoto(id, principal.user)
    }


}