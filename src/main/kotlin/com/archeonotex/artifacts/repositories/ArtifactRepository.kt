package com.archeonotex.artifacts.repositories

import com.archeonotex.artifacts.models.Artifact
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface ArtifactRepository : JpaRepository<Artifact, UUID> {
    fun findAllByProjectId(projectId: UUID): List<Artifact>
    fun findByProjectIdAndFindNumber(projectId: UUID, findNumber: String): Optional<Artifact>
    fun existsByProjectIdAndFindNumber(projectId: UUID, findNumber: String): Boolean
}