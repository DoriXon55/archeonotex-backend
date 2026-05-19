package com.archeonotex.find.dtos

import java.util.UUID

data class AddFindPhotoInput(
    val findId: UUID,
    val storageKey: String,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String
)
