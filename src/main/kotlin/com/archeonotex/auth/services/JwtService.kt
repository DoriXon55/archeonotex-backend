package com.archeonotex.auth.services

import com.archeonotex.auth.config.AuthUser
import com.archeonotex.common.config.AppProperties
import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.Instant
import java.util.Date
import java.util.UUID
import javax.crypto.SecretKey

/**
 * Issues and verifies short-lived access tokens (JWT, HS256).
 *
 * The token subject is the user ID, not the e-mail: the e-mail of a Google account can change,
 * the ID in our database never does.
 */
@Service
class JwtService(properties: AppProperties) {

    // Built once; Keys.hmacShaKeyFor throws at startup if the secret is too short for HS256.
    private val key: SecretKey = Keys.hmacShaKeyFor(properties.jwt.secret.toByteArray(Charsets.UTF_8))
    private val ttl: Duration = properties.jwt.accessTokenTtl

    fun generateAccessToken(userId: UUID): String {
        val now = Instant.now()
        return Jwts.builder()
            .subject(userId.toString())
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plus(ttl)))
            .signWith(key)
            .compact()
    }

    /**
     * Returns the user from a valid token, or null when the token is malformed, tampered with or expired.
     * The token is parsed once (signature + expiry are checked by the parser).
     */
    fun parseAccessToken(token: String): AuthUser? =
        try {
            val claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).payload
            AuthUser(UUID.fromString(claims.subject))
        } catch (e: JwtException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
}