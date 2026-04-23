package com.archeonotex.auth.services

import com.archeonotex.auth.models.RefreshToken
import com.archeonotex.auth.repositories.RefreshTokenRepository
import com.archeonotex.user.models.User
import com.archeonotex.user.repositories.UserRepository
import graphql.GraphQLException
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.security.MessageDigest
import java.time.LocalDateTime
import java.util.UUID



/**
 * Service responsible for managing refresh tokens.
 * Refresh tokens are stored as SHA-256 hashes for security —
 * only the raw token is returned to the client.
 *
 * @property refreshTokenRepository for persisting tokens
 * @property userRepository for loading user data during rotation
 */
@Service
class RefreshTokenService(
    private val refreshTokenRepository: RefreshTokenRepository,
    private val userRepository: UserRepository
)
{
    @Value("\${jwt.refresh-expiration-days:30}")
    private var refreshExpirationDays: Long = 30


    /**
     * Creates and persists a new refresh token for the given user.
     * Only the SHA-256 hash is stored in the database.
     *
     * @param user the user to generate the token for
     * @return raw (unhashed) refresh token to be sent to the client
     */
    fun createRefreshToken(user: User): String
    {
        val rawToken = UUID.randomUUID().toString() + UUID.randomUUID().toString()
        val tokenHash = hashToken(rawToken)
        refreshTokenRepository.save(
            RefreshToken(
                user = user,
                tokenHash = tokenHash,
                expiresAt = LocalDateTime.now().plusDays(refreshExpirationDays)
            )
        )
        return rawToken
    }

    /**
     * Validates and rotates a refresh token.
     * The old token is revoked and a new one is issued (one-time use).
     *
     * @param rawToken the raw refresh token sent by the client
     * @return pair of the token's owner [User] and new raw refresh token
     * @throws GraphQLException if token is invalid or expired
     */
    fun rotateRefreshToken(rawToken: String): Pair<User, String>
    {
        val tokenHash = hashToken(rawToken)
        val refreshToken = refreshTokenRepository.findByTokenHash(tokenHash) ?: throw GraphQLException("Invalid refresh token")

        if (!refreshToken.isValid()) throw GraphQLException("Token expired")

        refreshToken.revokedAt = LocalDateTime.now()
        refreshTokenRepository.save(refreshToken)

        val newRawToken = createRefreshToken(refreshToken.user)
        return Pair(refreshToken.user, newRawToken)


    }

    /**
     * Revokes all active refresh tokens for the given user.
     * Used during logout or password change.
     *
     * @param user the user whose tokens should be revoked
     */
    fun revokeAllUserTokens(user: User)
    {
        refreshTokenRepository.revokeAllByUserId(user.id!!)
    }
    private fun hashToken(rawToken: String): String
    {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(rawToken.toByteArray()).joinToString("") { "%02x".format(it) }
    }




}