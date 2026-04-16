package com.archeonotex.reminder

import com.archeonotex.auth.models.User
import com.archeonotex.common.enums.ReminderType
import com.archeonotex.common.enums.SyncStatus
import com.archeonotex.project.Project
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
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedBy
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "reminders")
@EntityListeners(AuditingEntityListener::class)
class Reminder(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    var project: Project,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User,

    @Column(name = "title", nullable = false, length = 255)
    var title: String,

    @Column(name = "description", columnDefinition = "TEXT")
    var description: String?,

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    var type: ReminderType = ReminderType.PERMIT_EXPIRY,

    @Column(name = "remind_at", nullable = false)
    var remindAt: LocalDate,

    @Column(name = "days_before", nullable = false)
    var daysBefore: Int,

    @Column(name = "permit_expires_at")
    var permitExpiresAt: LocalDate?,

    @Column(name = "report_deadline_at")
    var reportDeadlineAt: LocalDate?,

    @Column(name = "is_dismissed", nullable = false)
    var isDismissed: Boolean = false,

    @Enumerated(EnumType.STRING)
    @Column(name = "sync_status", nullable = false, length = 10)
    var syncStatus: SyncStatus = SyncStatus.SYNCED,

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
)