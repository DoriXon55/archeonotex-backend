package com.archeonotex.auth.services

import com.archeonotex.auth.dto.AuthResponse
import com.archeonotex.common.errors.InvalidCredentialsException
import com.archeonotex.user.models.User
import com.archeonotex.user.models.toProfileResponse
import com.archeonotex.user.repositories.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuthServiceImpl(
    private val googleAuthService: GoogleAuthService,
    private val accountService: AccountService,
    private val userRepository: UserRepository,
    private val jwtService: JwtService,
    private val refreshTokenService: RefreshTokenService,
) : AuthService {


    override fun loginWithGoogle(idToken: String): AuthResponse {
        val identity = googleAuthService.verify(idToken)
        val user = accountService.findOrCreate(identity)
        return issueTokens(user)
    }

    @Transactional
    override fun refresh(refreshToken: String): AuthResponse {
        val userId = refreshTokenService.consume(refreshToken)
        val user = userRepository.findById(userId)
            .orElseThrow { InvalidCredentialsException("User no longer exists") }
        return issueTokens(user)
    }

    override fun logout(refreshToken: String) {
        refreshTokenService.revoke(refreshToken)
    }

    private fun issueTokens(user: User): AuthResponse {
        val userId = requireNotNull(user.id) { "User must be saved before issuing tokens" }
        return AuthResponse(
            accessToken = jwtService.generateAccessToken(userId),
            refreshToken = refreshTokenService.create(userId),
            user = user.toProfileResponse(),
        )
    }
}