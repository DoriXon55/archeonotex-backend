package com.archeonotex.note.dto

import java.util.UUID

data class AddPhotoInput(
    val noteId: UUID,
    val storageKey: String,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String
)
