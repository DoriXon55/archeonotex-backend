package com.archeonotex.auth.services

import com.archeonotex.auth.dto.AuthPayload
import com.archeonotex.user.dto.UserLogin
import com.archeonotex.user.dto.UserRegister

/**
 * Service responsible for managing user authentication, registration, and token generation.
 * Handles both local (password-based) and OAuth2 (Google) authentication flows.
 */
interface AuthService {

    /**
     * Registers a new user in the system using local credentials.
     *
     * @param input is user register data containing email, password, and full name
     * @return [AuthPayload] with access token, refresh token, and user profile data
     * @throws graphql.GraphQLException if email is already taken
     */
    fun registerUser(input: UserRegister): AuthPayload

    /**
     * Logs an existing user into the system using email and password.
     *
     * @param input is user login data containing email and password
     * @return [AuthPayload] with access token, refresh token, and user profile data
     * @throws graphql.GraphQLException if user is not found, password does not match, or user uses OAuth2
     */
    fun loginUser(input: UserLogin): AuthPayload

    /**
     * Authenticates a user via Google OAuth2.
     * Verifies the provided Google ID Token, creates a new user if one does not exist,
     * and issues internal JWT tokens.
     *
     * @param idToken raw Google ID token sent by the mobile client
     * @return [AuthPayload] with access token, refresh token, and user profile data
     * @throws graphql.GraphQLException if the Google token is invalid or expired
     */
    fun loginWithGoogle(idToken: String): AuthPayload

    /**
     * Issues a new access token using a valid refresh token.
     * The old refresh token is revoked and a new one is returned (rotation).
     *
     * @param token raw refresh token sent by the client
     * @return [AuthPayload] with new access token and rotated refresh token
     * @throws graphql.GraphQLException if refresh token is invalid or expired
     */
    fun refreshToken(token: String): AuthPayload

    /**
     * Revokes all active refresh tokens for the given user email.
     *
     * @param email the email of the user logging out
     * @return Boolean true if successful
     * @throws graphql.GraphQLException if user is not found
     */
    fun logout(email: String): Boolean
}