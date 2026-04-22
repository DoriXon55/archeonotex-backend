package com.archeonotex.auth.services

import com.archeonotex.user.models.User
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.stereotype.Service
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
    fun generateToken(user: User): String {
        // TODO
    }


    /**
     * Extracts the email (subject) from a JWT token
     *
     * @param token raw JWT string
     * @return email stored in the token subject
     */
    fun extractEmail(token: String): String {
        // TODO
    }

    /**
     * Checks whether the token is structurally valid and not expired
     *
     * @param token raw JWT string
     * @return true if valid, false otherwise
     */
    fun isValid(token: String): Boolean = runCatching { getClaims(token) }.isSuccess


    private fun getClaims(token: String){
        // TODO
    }

    private fun getSigningKey(): SecretKey{
        // TODO
        Keys.hmacShaKeyFor(secret.toByteArray())
    }


}