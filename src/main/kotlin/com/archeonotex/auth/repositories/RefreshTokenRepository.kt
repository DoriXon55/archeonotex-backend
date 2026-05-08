package com.archeonotex.auth.repositories

import com.archeonotex.auth.models.RefreshToken
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.graphql.data.GraphQlRepository
import java.util.UUID


@GraphQlRepository
interface RefreshTokenRepository : JpaRepository<RefreshToken, UUID> {
    fun findByTokenHash(tokenHash: String): RefreshToken?

    @Modifying
    @Query("UPDATE RefreshToken r SET r.revokedAt = NOW() WHERE r.user.id = :userId AND r.revokedAt IS NULL")
    fun revokeAllByUserId(userId: UUID)


}