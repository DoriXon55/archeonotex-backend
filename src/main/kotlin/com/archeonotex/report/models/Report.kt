package com.archeonotex.report.models

import com.archeonotex.common.interfaces.Ownable
import com.archeonotex.project.models.Project
import com.archeonotex.user.models.User
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.Version
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.Instant
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "reports")
@EntityListeners(AuditingEntityListener::class)
class Report(
    @Id override val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    var project: Project,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    override var user: User,

    @Column(name = "title", nullable = false, length = 255)
    var title: String,

    @Column(name = "file_key", length = 500)
    var fileKey: String?,

    @Version
    @Column(name = "version", nullable = false)
    var version: Int = 0,

    @Column(name = "generated_at")
    var generatedAt: LocalDateTime? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant,

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),

    ) : Ownable