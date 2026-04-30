package com.archeonotex.auth.resolver

import com.archeonotex.auth.dto.AuthPayload
import com.archeonotex.auth.services.AuthService
import com.archeonotex.user.dto.UserLogin
import com.archeonotex.user.dto.UserRegister
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Controller

/**
 * Resolver responsible for authenticate, login, register or logout user.
 * Acts as the GraphQL entry point, delegating business logic to [AuthService].
 *
 * @property authService to handle underlying authentication processes
 */
@Controller
class AuthResolver(
    private val authService: AuthService
) {

    /**
     * Login existing user to system using local credentials.
     *
     * @param input is user login data containing email and password
     * @return [AuthPayload] with access token, refresh token and user data
     */
    @MutationMapping
    fun login(@Argument input: UserLogin): AuthPayload {
        return authService.loginUser(input)
    }

    /**
     * Registers new user in system.
     *
     * @param input is user register data
     * @return [AuthPayload] with access token, refresh token and user data
     */
    @MutationMapping
    fun register(@Argument input: UserRegister): AuthPayload {
        return authService.registerUser(input)
    }

    /**
     * Authenticates user via Google OAuth2.
     *
     * @param idToken raw Google ID token obtained from the mobile client
     * @return [AuthPayload] with access token, refresh token and user data
     */
    @MutationMapping
    fun loginWithGoogle(@Argument idToken: String): AuthPayload {
        return authService.loginWithGoogle(idToken)
    }

    /**
     * Issues a new access token using a valid refresh token.
     * The old refresh token is revoked and a new one is returned (rotation).
     *
     * @param token raw refresh token sent by the client
     * @return [AuthPayload] with new access token and rotated refresh token
     */
    @MutationMapping
    fun refreshToken(@Argument token: String): AuthPayload {
        return authService.refreshToken(token)
    }

    /**
     * Logout user from system. Revokes active refresh tokens.
     *
     * @param authentication to access information about the currently logged in user
     * @return Boolean true if successful
     */
    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    fun logout(authentication: Authentication): Boolean {
        return authService.logout(authentication.name)
    }
}