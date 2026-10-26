package com.archeonotex.auth.services

import com.archeonotex.auth.dto.AuthResponse

/**
 * Login with Google, token refresh and logout. Login with e-mail and password is not supported:
 * the app uses only Google accounts (photos are stored on Google Drive anyway).
 */
interface AuthService {

    /**
     * Verifies the Google ID token, creates the account on first login and issues our tokens.
     * @throws com.archeonotex.common.errors.InvalidCredentialsException when the Google token is not valid
     */
    fun loginWithGoogle(idToken: String): AuthResponse

    /**
     * Exchanges a refresh token for a new access token and a new refresh token (the old one stops working).
     * @throws com.archeonotex.common.errors.InvalidCredentialsException when the token is unknown, expired or already used
     */
    fun refresh(refreshToken: String): AuthResponse

    /** Logs out this device only: revokes the given refresh token. Never fails. */
    fun logout(refreshToken: String)
}