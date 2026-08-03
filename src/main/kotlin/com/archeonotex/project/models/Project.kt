package com.archeonotex.project.models

import com.archeonotex.common.enums.SyncStatus
import com.archeonotex.common.interfaces.Ownable
import com.archeonotex.user.models.User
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
import jakarta.persistence.Table
import org.hibernate.annotations.SQLDelete
import org.hibernate.annotations.SQLRestriction
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "projects")
@SQLDelete(sql = "UPDATE projects SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
class Project(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override val id : UUID? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    override var user: User,

    @Column(name = "name", nullable = false, length = 255)
    var name: String,

    @Column(name = "description", columnDefinition = "TEXT")
    var description: String?,

    @Column(name = "azp_number", length = 50)
    var azpNumber: String?,

    @Column(name = "permit_number", length = 100)
    var permitNumber: String?,

    @Column(name = "permit_issued_at")
    var permitIssuedAt: LocalDate?,

    @Column(name = "permit_expires_at")
    var permitExpiresAt: LocalDate?,

    @Column(name = "report_deadline_at")
    var reportDeadlineAt: LocalDate?,

    @Column(name = "latitude", precision = 10, scale = 8)
    var latitude: BigDecimal?,

    @Column(name = "longitude", precision = 11, scale = 8)
    var longitude: BigDecimal?,

    @Column(name = "location_name", length = 255)
    var locationName: String?,

    @Column(name = "is_archived")
    var isArchived: Boolean = false,

    @Enumerated(EnumType.STRING)
    @Column(name = "sync_status", length = 10, nullable = false)
    var syncStatus: SyncStatus = SyncStatus.SYNCED,

    @Column(name = "deleted_at")
    var deletedAt: LocalDateTime? = null,


    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
) : Ownable