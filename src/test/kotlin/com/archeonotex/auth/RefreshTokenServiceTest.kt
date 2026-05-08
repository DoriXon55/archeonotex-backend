package com.archeonotex.auth

import com.archeonotex.auth.models.RefreshToken
import com.archeonotex.auth.repositories.RefreshTokenRepository
import com.archeonotex.auth.services.RefreshTokenService
import com.archeonotex.common.enums.AuthProvider
import com.archeonotex.user.models.User
import graphql.GraphQLException
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.just
import io.mockk.runs
import io.mockk.verify
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import java.time.LocalDateTime
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals


@ExtendWith(MockKExtension::class)
class RefreshTokenServiceTest {
    @MockK
    private lateinit var refreshTokenRepository: RefreshTokenRepository

    @InjectMockKs
    private lateinit var refreshTokenService: RefreshTokenService

    private var refreshExpirationDays: Long = 30




    private val mockUser = User(
        id = UUID.randomUUID(),
        email = "archeolog@test.com",
        fullName = "Indiana Jones",
        provider = AuthProvider.LOCAL

    )

    @Test
    fun `should create refresh token on user data`(){
        every { refreshTokenRepository.save(any()) } answers {firstArg()}

        val result = refreshTokenService.createRefreshToken(mockUser)

        assertNotNull(result)
        verify(exactly = 1) { refreshTokenRepository.save(any()) }
    }

    @Test
    fun `should validate and rotate user refresh token`(){
        val rawToken = "some-raw-token"
        val refreshToken = RefreshToken(
            id = UUID.randomUUID(),
            user = mockUser,
            tokenHash = rawToken,
            expiresAt = LocalDateTime.now().plusDays(refreshExpirationDays),
            createdAt = LocalDateTime.now(),
            revokedAt = null
        )


        every { refreshTokenRepository.save(any()) } answers {firstArg() }
        every { refreshTokenRepository.findByTokenHash(any()) } returns refreshToken

        val result = refreshTokenService.rotateRefreshToken(rawToken)

        assertNotNull(result)
        assertEquals(result.first.email, mockUser.email )

        verify(exactly = 2) { refreshTokenRepository.save(any()) }
    }


    @Test
    fun `should throw exception when token is invalid`(){

        val rawToken = "some-raw-token"
        val refreshToken = RefreshToken(
            id = UUID.randomUUID(),
            user = mockUser,
            tokenHash = rawToken,
            expiresAt = LocalDateTime.now().minusDays(refreshExpirationDays),
            createdAt = LocalDateTime.now(),
            revokedAt = LocalDateTime.now().minusDays(refreshExpirationDays)
        )


        every { refreshTokenRepository.findByTokenHash(any()) } returns refreshToken
        every { refreshTokenRepository.save(any()) } answers {firstArg() }

        assertThrows<GraphQLException> {
            refreshTokenService.rotateRefreshToken(rawToken)
        }

        verify(exactly = 0) { refreshTokenRepository.save(any()) }
    }

    @Test
    fun `should revoke all user tokens`(){
        every { refreshTokenRepository.revokeAllByUserId(mockUser.id!!) } just runs

        val result = refreshTokenService.revokeAllUserTokens(mockUser)

        assertNotNull(result)
        verify(exactly = 1) { refreshTokenRepository.revokeAllByUserId(mockUser.id!!) }

    }

    @Test
    fun `invalid token in rotate refresh token`(){
        val rawToken = "some-raw-token"
        every { refreshTokenRepository.findByTokenHash(any()) } returns null

        assertThrows<GraphQLException> {
            refreshTokenService.rotateRefreshToken(rawToken)
        }

        verify(exactly = 1) { refreshTokenRepository.findByTokenHash(any()) }
        verify(exactly = 0) { refreshTokenRepository.save(any()) }

    }

}