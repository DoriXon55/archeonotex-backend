package com.archeonotex.artifacts.repositories

import com.archeonotex.artifacts.models.ArtifactPhoto
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ArtifactPhotoRepository : JpaRepository<ArtifactPhoto, UUID> {
    fun findAllByFindId(findId: UUID) : List<ArtifactPhoto>
}