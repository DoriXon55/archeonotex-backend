package com.archeonotex.auth.services

import com.archeonotex.user.models.User
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.Date
import javax.crypto.SecretKey




/**
 * Service responsible for generation and validating JWT access tokens
 *
 * @property secret signing key loaded from configuration
 * @property expiration token lifetime in seconds
 */
@Service
class JwtService (
    @Value($$"${jwt.secret}") private val secret: String,
    @Value($$"${jwt.expiration:900}") private val expiration: Long
) {


    /**
     * Generates a signed JWT access token for the given user
     *
     * @param user the authenticated user
     * @return signed JWT string
     */
    fun generateToken(user: User): String = Jwts.builder()
        .subject(user.email)
        .claim("userId", user.id.toString())
        .issuedAt(Date())
        .expiration(Date(System.currentTimeMillis() + expiration * 1000))
        .signWith(getSigningKey())
        .compact()


    /**
     * Extracts the email (subject) from a JWT token
     *
     * @param token raw JWT string
     * @return email stored in the token subject
     */
    fun extractEmail(token: String): String = getClaims(token).subject

    /**
     * Checks whether the token is structurally valid and not expired
     *
     * @param token raw JWT string
     * @return true if valid, false otherwise
     */
    fun isValid(token: String): Boolean = runCatching { getClaims(token) }.isSuccess


    private fun getClaims(token: String) = Jwts.parser().verifyWith(getSigningKey())
        .build().parseSignedClaims(token).payload

    private fun getSigningKey(): SecretKey = Keys.hmacShaKeyFor(secret.toByteArray())


}