package com.archeonotex.auth.services

import com.archeonotex.auth.dto.AuthPayload
import com.archeonotex.common.enums.AuthProvider
import com.archeonotex.user.dto.UserLogin
import com.archeonotex.user.dto.UserRegister
import com.archeonotex.user.models.User
import com.archeonotex.user.models.toProfileResponse
import com.archeonotex.user.repositories.UserRepository
import graphql.GraphQLException
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Implementation of [AuthService].
 * Handles the core business logic for authentication and cryptography.
 *
 * @property userRepository to manipulate user information in database
 * @property passwordEncoder for encoding and verifying user passwords
 * @property jwtService for generating access tokens
 * @property refreshTokenService for generating and managing refresh tokens
 * @property googleClientId Google OAuth2 client ID used for token verification
 */
@Service
class AuthServiceImpl(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val refreshTokenService: RefreshTokenService,
    private val googleAuthService: GoogleAuthService,
    @Value("\${spring.security.oauth2.client.registration.google.client-id:default-id}")
    private val googleClientId: String
) : AuthService {



    @Transactional
    override fun registerUser(input: UserRegister): AuthPayload {
        if (userRepository.existsByEmail(input.email)) {
            throw GraphQLException("User with this email already exists")
        }

        val user = User(
            email = input.email,
            passwordHash = passwordEncoder.encode(input.password),
            fullName = input.fullName,
            provider = AuthProvider.LOCAL
        )
        val savedUser = userRepository.save(user)

        return createAuthPayload(savedUser)
    }

    @Transactional(readOnly = true)
    override fun loginUser(input: UserLogin): AuthPayload {
        val user = userRepository.findByEmail(input.email)
            ?: throw GraphQLException("User with this email doesn't exist")

        if (user.provider != AuthProvider.LOCAL || user.passwordHash == null) {
            throw GraphQLException("Please login with ${user.provider}")
        }

        if (!passwordEncoder.matches(input.password, user.passwordHash)) {
            throw GraphQLException("Invalid credentials")
        }

        return createAuthPayload(user)
    }

    @Transactional
    override fun loginWithGoogle(idToken: String): AuthPayload {
        val user = googleAuthService.verifyAndGetUser(idToken)
        return createAuthPayload(user)
    }

    @Transactional
    override fun refreshToken(token: String): AuthPayload {
        val (user, newRefreshToken) = refreshTokenService.rotateRefreshToken(token)
        return AuthPayload(
            user = user.toProfileResponse(),
            accessToken = jwtService.generateToken(user),
            refreshToken = newRefreshToken
        )
    }

    @Transactional
    override fun logout(email: String): Boolean {
        val user = userRepository.findByEmail(email)
            ?: throw GraphQLException("User not found")

        refreshTokenService.revokeAllUserTokens(user)
        return true
    }

    /**
     * Helper method to generate both JWT and Refresh Token, and map User to Profile Response.
     *
     * @param user the authenticated user entity
     * @return [AuthPayload] populated with tokens and user data
     */
    private fun createAuthPayload(user: User): AuthPayload {
        return AuthPayload(
            user = user.toProfileResponse(),
            accessToken = jwtService.generateToken(user),
            refreshToken = refreshTokenService.createRefreshToken(user)
        )
    }
}