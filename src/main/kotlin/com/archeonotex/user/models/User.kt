package com.archeonotex.user.models

import com.archeonotex.user.dto.UserProfileResponse
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * Account of a user. Login is only with Google, so there is no password and no provider column
 **/
@Entity
@Table(name = "users")
class User(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @Column(name = "google_sub", nullable = false, unique = true, updatable = false)
    val googleSub: String,

    @Column(name = "email", nullable = false)
    var email: String,

    @Column(name = "full_name")
    var fullName: String?,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
)

fun User.toProfileResponse(): UserProfileResponse = UserProfileResponse(
    id = requireNotNull(id),
    email = email,
    fullName = fullName,
)