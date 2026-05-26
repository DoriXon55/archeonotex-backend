package com.archeonotex.find.repositories

import com.archeonotex.find.models.FindPhoto
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface FindPhotoRepository : JpaRepository<FindPhoto, UUID> {
    fun findAllByFindId(findId: UUID) : List<FindPhoto>
}