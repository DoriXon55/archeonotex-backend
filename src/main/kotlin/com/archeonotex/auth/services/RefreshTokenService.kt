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


@Service
class RefreshTokenService(
    private val refreshTokenRepository: RefreshTokenRepository,
    private val userRepository: UserRepository
)
{
    @Value("\${jwt.refresh-expiration-days:30}")
    private var refreshExpirationDays: Long = 30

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