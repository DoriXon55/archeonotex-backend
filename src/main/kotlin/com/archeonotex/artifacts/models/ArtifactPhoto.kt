package com.archeonotex.artifacts.models

import jakarta.persistence.*
import org.hibernate.annotations.SQLDelete
import org.hibernate.annotations.SQLRestriction
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.util.UUID
import java.time.Instant

@Entity
@Table(name = "find_photos")
@SQLDelete(sql = "UPDATE find_photos SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@EntityListeners(AuditingEntityListener::class)
class ArtifactPhoto(


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "find_id", nullable = false)
    var artifact: Artifact,

    @Column(name = "file_id", nullable = false, length = 500)
    var fileId: String,

    @Column(name = "file_name", nullable = false, length = 255)
    var fileName: String,

    @Column(name = "file_size", nullable = false)
    var fileSize: Long,

    @Column(name = "mime_type", nullable = false, length = 100)
    var mimeType: String,

    @Column(name = "sort_order", nullable = false)
    var sortOrder: Int = 0,

    @Version
    @Column(name = "version", nullable = false)
    var version: Int = 0,

    @Column(name = "deleted_at")
    var deletedAt: Instant? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),
)