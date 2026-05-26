package com.archeonotex.ai.services

import com.archeonotex.find.repositories.FindPhotoRepository
import com.archeonotex.find.repositories.FindRepository
import com.archeonotex.note.repositories.NotePhotoRepository
import com.archeonotex.note.repositories.NoteRepository

class AiDescriptionServiceImpl(
    private val chatClient: ChatClient.Builder
    private val findRepository: FindRepository,
    private val noteRepository: NoteRepository,
    private val findPhotoRepository: FindPhotoRepository,
    private val notePhotoRepository: NotePhotoRepository,
    private val r2Service: R2Service
) {
}