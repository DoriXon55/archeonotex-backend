package com.archeonotex.auth.resolver

import com.archeonotex.auth.dto.AuthPayload
import com.archeonotex.auth.services.JwtService
import com.archeonotex.auth.services.RefreshTokenService
import com.archeonotex.user.dto.CreateUserInput
import com.archeonotex.user.models.User
import com.archeonotex.user.repositories.UserRepository
import graphql.GraphQLException
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Controller


/**
 * Resolver responsible for authenticate, login, register or logout user
 *
 * @property [refreshTokenService] to generate refresh token
 * @property [userRepository] to manipulate user information in service
 * @property [passwordEncoder] for encoding user password
 * @property [jwtService] for generating access token, refresh token
 */
@Controller
class AuthResolver (
    private val refreshTokenService: RefreshTokenService,
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService
) {


    /**
     * Login existing user to system
     *
     * @param email is user account email
     * @param password is user password for that account
     * @return [AuthPayload] with access token, refresh token and user data
     * @throws GraphQLException if user is not found or password do not match
     */

    @MutationMapping
    fun login(@Argument email: String, @Argument password: String): AuthPayload {
        val user = userRepository.findByEmail(email) ?: throw GraphQLException("User not found")

        if (!passwordEncoder.matches(password, user.passwordHash))
            throw GraphQLException("Passwords do not match")

        return AuthPayload(
            user = user,
            refreshToken = refreshTokenService.createRefreshToken(user),
            accessToken = jwtService.generateToken(user)
        )
    }

    /**
     * Registers new user in system
     *
     * @param input is user register data
     * @return [AuthPayload] with access token, refresh token and user data
     * @throws GraphQLException if email is already taken or there is no password
     */
    @MutationMapping
    fun register(@Argument input: CreateUserInput): AuthPayload {

        if (userRepository.existsByEmail(input.email)){
            throw GraphQLException("User already exists")
        }

        val user = User(
            email = input.email,
            passwordHash = passwordEncoder.encode(input.password ?: throw GraphQLException("Passwords is required")),
            fullName = input.fullName)

        userRepository.save(user)

        return AuthPayload(
            user = user,
            refreshToken = refreshTokenService.createRefreshToken(user),
            accessToken = jwtService.generateToken(user)
        )
    }

    /**
     * Issues a new access token using a valid refresh token.
     * The old refresh token is revoked and a new one is returned (rotation).
     *
     * @param token raw refresh token sent by the client
     * @return [AuthPayload] with new access token and rotated refresh token
     * @throws GraphQLException if refresh token is invalid or expired
     */
    @MutationMapping
    fun refreshToken(@Argument token: String): AuthPayload {
        val (user, newRefreshToken) = refreshTokenService.rotateRefreshToken(token)
        return AuthPayload(
            user = user,
            accessToken = jwtService.generateToken(user),
            refreshToken = newRefreshToken
        )
    }


    /**
     * Logout user from system
     *
     * @param authentication to access information about user
     * @return Boolean true
     */
    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    fun logout(authentication: Authentication) : Boolean {
        val user = userRepository.findByEmail(authentication.name)!!
        refreshTokenService.revokeAllUserTokens(user)
        return true
    }


}