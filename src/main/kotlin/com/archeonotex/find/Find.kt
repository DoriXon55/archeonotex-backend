package com.archeonotex.find

import com.archeonotex.auth.models.User
import com.archeonotex.common.enums.SyncStatus
import com.archeonotex.note.Note
import com.archeonotex.project.Project
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "finds")
class Find(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id", nullable = true)
    var note: Note? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    var project: Project,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User,

    @Column(name = "find_number", nullable = false, length = 50)
    var findNumber: String,

    @Column(name = "name", nullable = false)
    var name: String,

    @Column(name = "material", length = 100)
    var material: String? = null,

    @Column(name = "dimensions", length = 255)
    var dimensions: String? = null,

    @Column(name = "weight" ,precision = 8, scale = 2)
    var weight: BigDecimal? = null,

    @Column(name = "condition_state", length = 20)
    var conditionState: String? = null,

    @Column(name = "context" ,length = 255)
    var context: String? = null,

    @Column(name = "depth", precision = 6, scale = 2)
    var depth: BigDecimal? = null,

    @Column(name = "latitude", precision = 10, scale = 8)
    var latitude: BigDecimal? = null,

    @Column(name = "longitude", precision = 11, scale = 8)
    var longitude: BigDecimal? = null,

    @Column(name = "ai_description", columnDefinition = "TEXT")
    var aiDescription: String? = null,

    @Column(name = "ai_analyzed_at")
    var aiAnalyzedAt: LocalDateTime? = null,

    @Column(name = "recorded_at", nullable = false)
    var recordedAt: LocalDateTime,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),

    @Enumerated(EnumType.STRING)
    @Column(name = "sync_status", nullable = false, length = 10)
    var syncStatus: SyncStatus = SyncStatus.SYNCED

) {
    @PreUpdate
    fun preUpdate() {
        updatedAt = LocalDateTime.now()
    }
}