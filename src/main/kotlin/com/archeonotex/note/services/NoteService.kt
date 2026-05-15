package com.archeonotex.note.services

import com.archeonotex.note.dto.AddPhotoInput
import com.archeonotex.note.dto.CreateNoteInput
import com.archeonotex.note.dto.UpdateNoteInput
import com.archeonotex.note.models.Note
import com.archeonotex.note.models.NotePhoto
import com.archeonotex.user.models.User
import java.util.UUID


interface NoteService {
    fun getNotesForProject(projectId: UUID, user: User) : List<Note>
    fun createNote(input: CreateNoteInput, user: User) : Note
    fun deleteNote(id: UUID, user: User) : Boolean
    fun updateNote(id: UUID, input: UpdateNoteInput, user: User) : Note
    fun addPhotoToNote(input: AddPhotoInput, user: User) : NotePhoto
    fun deletePhoto(id: UUID, user: User) : Boolean

}