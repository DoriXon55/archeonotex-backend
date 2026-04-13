package com.archeonotex.auth.models

import com.archeonotex.common.enums.AuthProvider
import com.archeonotex.common.enums.SubscriptionType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.PreUpdate
import jakarta.persistence.Table
import jakarta.validation.constraints.Email
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "users")
class User (
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    @Column(nullable = false, unique = true, length = 255)
    @Email
    var email: String,

    @Column(name = "password_hash", length = 255)
    var passwordHash: String? = null,

    @Column(name = "full_name", nullable = false, length = 255)
    var fullName: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    var provider: AuthProvider = AuthProvider.LOCAL,

    @Column(name = "provider_id", length = 255)
    var providerId: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    var subscription: SubscriptionType = SubscriptionType.FREE,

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