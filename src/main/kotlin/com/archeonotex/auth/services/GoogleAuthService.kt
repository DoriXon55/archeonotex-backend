package com.archeonotex.auth.services

import com.archeonotex.common.errors.InvalidCredentialsException
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import org.springframework.stereotype.Service
import java.security.GeneralSecurityException

/** What we take from a verified Google ID token. [sub] is the stable Google account ID. */
data class GoogleIdentity(
    val sub: String,
    val email: String,
    val fullName: String?,
)

/**
 * Verifies Google ID tokens sent by the mobile app. Does not touch the database.
 */
@Service
class GoogleAuthService(private val verifier: GoogleIdTokenVerifier) {

    /**
     * @throws InvalidCredentialsException when the token is invalid, expired, issued for another client,
     *         or the account e-mail is missing / not verified.
     *
     * IOException (Google public keys could not be downloaded) is deliberately not caught:
     * that is a server-side problem (HTTP 500), not bad credentials (HTTP 401).
     */
    fun verify(idToken: String): GoogleIdentity {
        val token: GoogleIdToken? = try {
            verifier.verify(idToken)
        } catch (e: GeneralSecurityException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
        if (token == null) throw InvalidCredentialsException("Invalid Google ID token")

        val payload = token.payload
        val email: String = payload.email ?: throw InvalidCredentialsException("Google token has no e-mail")
        if (payload.emailVerified != true) throw InvalidCredentialsException("Google e-mail is not verified")

        return GoogleIdentity(
            sub = payload.subject,
            email = email,
            fullName = payload["name"] as? String,
        )
    }
}