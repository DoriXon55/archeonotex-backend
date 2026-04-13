package com.archeonotex.note

import com.archeonotex.auth.models.User
import com.archeonotex.common.enums.SyncStatus
import com.archeonotex.project.Project
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID


@Entity
@Table(name = "notes")
class Note (
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id : UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    var project : Project,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User,

    @Column(name = "title", nullable = false, length = 255)
    var title: String,

    @Column(name = "content", columnDefinition = "TEXT")
    var content: String?,

    @Column(name = "latitude", precision = 10, scale = 8)
    var latitude: BigDecimal?,

    @Column(name = "longitude", precision = 11, scale = 8)
    var longitude: BigDecimal?,

    @Column(name = "recorded_at", nullable = false)
    var recorderAt: LocalDateTime?,

    @Column(name = "ai_description", columnDefinition = "TEXT")
    var aiDescription: String?,

    @Column(name = "ai_analyzed_at")
    var aiAnalyzedAt: LocalDateTime?,

    @Enumerated(EnumType.STRING)
    @Column(name = "sync_status", nullable = false, length = 10)
    var syncStatus : SyncStatus = SyncStatus.SYNCED,


    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
) {
    @PreUpdate
    fun onUpdate(){
        updatedAt = LocalDateTime.now()
    }
}

