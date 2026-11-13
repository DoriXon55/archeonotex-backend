package com.archeonotex.auth.services

import com.archeonotex.auth.models.RefreshToken
import com.archeonotex.auth.repositories.RefreshTokenRepository
import com.archeonotex.common.config.AppProperties
import com.archeonotex.common.errors.InvalidCredentialsException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.UUID

/**
 * Long-lived refresh tokens. Only a SHA-256 hash is stored; the raw token exists only on the phone.
 * Each token can be used once (rotation): refreshing consumes it and issues a new one.
 */
@Service
class RefreshTokenService(
    private val repository: RefreshTokenRepository,
    properties: AppProperties,
) {
    private val ttl: Duration = properties.jwt.refreshTokenTtl
    private val random = SecureRandom()

    /** @return raw token to send to the client */
    @Transactional
    fun create(userId: UUID): String {
        val rawToken = newRawToken()
        repository.save(
            RefreshToken(userId = userId, tokenHash = hash(rawToken), expiresAt = Instant.now().plus(ttl)),
        )
        return rawToken
    }

    /**
     * Uses up a refresh token and returns its owner.
     *
     * Revoking is a single conditional UPDATE ("... WHERE revoked_at IS NULL"): if two requests try to use
     * the same token at the same time, exactly one gets the row (result 1) and the other gets 0 and is rejected.
     */
    @Transactional
    fun consume(rawToken: String): UUID {
        val now = Instant.now()
        val token = repository.findByTokenHash(hash(rawToken))
            ?: throw InvalidCredentialsException("Unknown refresh token")
        if (!token.expiresAt.isAfter(now)) throw InvalidCredentialsException("Refresh token expired")
        if (repository.revokeIfActive(requireNotNull(token.id), now) != 1) {
            throw InvalidCredentialsException("Refresh token already used")
        }
        return token.userId
    }

    /** Logout of one device. Unknown or already revoked tokens are ignored (logout should not fail). */
    @Transactional
    fun revoke(rawToken: String) {
        val token = repository.findByTokenHash(hash(rawToken)) ?: return
        repository.revokeIfActive(requireNotNull(token.id), Instant.now())
    }

    /** 32 random bytes (256 bits) from a cryptographic generator, URL-safe Base64. */
    private fun newRawToken(): String {
        val bytes = ByteArray(32)
        random.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private fun hash(rawToken: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(rawToken.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}