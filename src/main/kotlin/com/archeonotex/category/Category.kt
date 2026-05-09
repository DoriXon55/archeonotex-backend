package com.archeonotex.category

import com.archeonotex.user.models.User
import com.archeonotex.project.models.Project
import jakarta.persistence.*
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "categories")
@EntityListeners(AuditingEntityListener::class)
class Category(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = true)
    var project: Project? = null,

    @Column(nullable = false, length = 100)
    var name: String,

    @Column(length = 7)
    var color: String? = null,

    @Column(length = 50)
    var icon: String? = null,

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)