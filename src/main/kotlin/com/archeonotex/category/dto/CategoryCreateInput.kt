package com.archeonotex.category.dto

import java.util.UUID

data class CategoryCreateInput (
    val projectId: UUID,
    val name: String,
    val color: String?,
    val icon: String?
)