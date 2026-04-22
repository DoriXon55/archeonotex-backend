package com.archeonotex.report.templates

import com.archeonotex.user.models.User
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.LocalDateTime
import java.util.UUID


@Entity
@Table(name = "report_templates")
@EntityListeners(AuditingEntityListener::class)
class ReportTemplates(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id : UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    var user: User? = null,

    @Column(name = "name", nullable = false, length = 255)
    var name: String,

    @Column(name = "description")
    var description: String?,

    @Column(name = "file_key", nullable = false, length = 500)
    var fileKey: String,

    @Column(name = "is_system", nullable = false)
    var isSystem: Boolean = false,

    @CreatedDate
    @Column(name = "created_at", nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)