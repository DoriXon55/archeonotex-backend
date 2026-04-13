package com.archeonotex.report.templates

import com.archeonotex.auth.models.User
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDateTime
import java.util.UUID


@Entity
@Table(name = "report_templates")
class ReportTemplates(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id : UUID? = null,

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

    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now()
)