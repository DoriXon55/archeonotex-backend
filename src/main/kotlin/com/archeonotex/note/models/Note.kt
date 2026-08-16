package com.archeonotex.note.models

import com.archeonotex.category.models.Category
import com.archeonotex.user.models.User
import com.archeonotex.common.interfaces.Ownable
import com.archeonotex.project.models.Project
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import jakarta.persistence.Version
import org.hibernate.annotations.SQLDelete
import org.hibernate.annotations.SQLRestriction
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID
import java.time.Instant


@Entity
@Table(name = "notes")
@SQLDelete(sql = "UPDATE notes SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@EntityListeners(AuditingEntityListener::class)
class Note (
    @Id override val id : UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    var project : Project,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    override var user: User,

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "note_categories",
        joinColumns = [JoinColumn(name = "note_id")],
        inverseJoinColumns = [JoinColumn(name = "category_id")]
    )
    var categories: MutableSet<Category> = mutableSetOf(),

    @OneToMany(mappedBy = "note", cascade = [CascadeType.ALL], orphanRemoval = true)
    var photos: MutableList<NotePhoto> = mutableListOf(),


    @Column(name = "title", nullable = false, length = 255)
    var title: String,

    @Column(name = "content", columnDefinition = "TEXT")
    var content: String?,

    @Column(name = "latitude", precision = 10, scale = 8)
    var latitude: BigDecimal?,

    @Column(name = "altitude", precision = 8, scale = 2)
    var altitude: BigDecimal? = null,

    @Column(name = "longitude", precision = 11, scale = 8)
    var longitude: BigDecimal?,

    @Column(name = "recorded_at", nullable = false)
    var recordedAt: LocalDateTime?,


    @Version
    @Column(name = "version", nullable = false)
    var version: Int = 0,

    @Column(name = "deleted_at")
    var deletedAt: LocalDateTime? = null,


    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant,

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant
) : Ownable