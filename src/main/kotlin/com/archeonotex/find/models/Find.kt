package com.archeonotex.find.models

import com.archeonotex.common.enums.SyncStatus
import com.archeonotex.common.interfaces.Ownable
import com.archeonotex.note.models.Note
import com.archeonotex.project.models.Project
import com.archeonotex.user.models.User
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import org.hibernate.annotations.SQLDelete
import org.hibernate.annotations.SQLRestriction
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "finds")
@SQLDelete(sql = "UPDATE finds SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@EntityListeners(AuditingEntityListener::class)
class Find(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id", nullable = true)
    var note: Note? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    var project: Project,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    override var user: User,

    @OneToMany(mappedBy = "find", cascade = [CascadeType.ALL], orphanRemoval = true)
    var photos: MutableList<FindPhoto> = mutableListOf(),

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


    @Column(name = "recorded_at", nullable = false)
    var recordedAt: LocalDateTime,

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),

    @Enumerated(EnumType.STRING)
    @Column(name = "sync_status", nullable = false, length = 10)
    var syncStatus: SyncStatus = SyncStatus.SYNCED,

    @Column(name = "deleted_at")
    var deletedAt: LocalDateTime? = null


) : Ownable