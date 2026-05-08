package com.archeonotex.auth

import com.archeonotex.auth.services.AuthServiceImpl
import com.archeonotex.auth.services.GoogleAuthService
import com.archeonotex.auth.services.JwtService
import com.archeonotex.auth.services.RefreshTokenService
import com.archeonotex.common.enums.AuthProvider
import com.archeonotex.common.enums.SubscriptionType
import com.archeonotex.user.dto.UserLogin
import com.archeonotex.user.dto.UserRegister
import com.archeonotex.user.models.User
import com.archeonotex.user.repositories.UserRepository
import graphql.GraphQLException
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.just
import io.mockk.runs
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.security.crypto.password.PasswordEncoder
import java.time.LocalDateTime
import java.util.UUID
import kotlin.test.assertEquals


@ExtendWith(MockKExtension::class)
class AuthServiceTest {
    @MockK
    private lateinit var userRepository: UserRepository

    @MockK
    private lateinit var passwordEncoder: PasswordEncoder

    @MockK
    private lateinit var googleAuthService: GoogleAuthService

    @MockK
    private lateinit var jwtService: JwtService

    @MockK
    private lateinit var refreshTokenService: RefreshTokenService


    @InjectMockKs
    private lateinit var authService: AuthServiceImpl


    private var idToken: String = "some-string-like-id-token"

    @Test
    fun `should create user when login via google for the first time`() {
        // GIVEN

        val mockUser = User (
            id = UUID.randomUUID(),
            email = "some-string-like-email",
            fullName = "some-string-like-full name",
            provider = AuthProvider.GOOGLE,
            subscription = SubscriptionType.FREE,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now(),
        )

        every { googleAuthService.verifyAndGetUser(idToken) } returns mockUser
        every { jwtService.generateToken(mockUser) } returns "mocked-access-token"
        every { refreshTokenService.createRefreshToken(mockUser) } returns "mocked-refresh-token"

        // WHEN
        val result = authService.loginWithGoogle(idToken)


        // THEN
        assertNotNull(result)
        assertEquals("mocked-access-token", result.accessToken)
        assertEquals("mocked-refresh-token", result.refreshToken)
        assertEquals("some-string-like-email", result.user.email)

        verify(exactly = 1) { googleAuthService.verifyAndGetUser(idToken) }
        verify(exactly = 1) { jwtService.generateToken(mockUser) }
        verify(exactly = 1) { refreshTokenService.createRefreshToken(mockUser) }
    }


    @Test
    fun `should register successfully via local auth`(){
        val mockUser = User (
            id = UUID.randomUUID(),
            email = "some-string-like-email",
            fullName = "some-string-like-full name",
            passwordHash = "some-string-like-password",
            provider = AuthProvider.LOCAL,
            subscription = SubscriptionType.FREE,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now(),
        )

        val mockUserRegister = UserRegister(
            email = "some-string-like-email",
            fullName = "some-string-like-full name",
            password = "some-string-like-password",
        )

        every { userRepository.existsByEmail(any()) } returns false
        every { userRepository.save(any()) } returns mockUser
        every { jwtService.generateToken(any()) } returns "mocked-access-token"
        every { refreshTokenService.createRefreshToken(mockUser) } returns "mocked-refresh-token"
        every { passwordEncoder.encode(any()) } returns "some-string-like-password"


        val result = authService.registerUser(mockUserRegister)

        assertNotNull(result)
        assertEquals("mocked-access-token", result.accessToken)
        assertEquals("mocked-refresh-token", result.refreshToken)
        assertEquals("some-string-like-email", result.user.email)



        verify(exactly = 1) { userRepository.existsByEmail(any()) }
        verify(exactly = 1) { userRepository.save(any()) }

    }

    @Test
    fun `should login user successfully via local auth`() {
        val mockUser = User (
            id = UUID.randomUUID(),
            email = "some-string-like-email",
            fullName = "some-string-like-full name",
            passwordHash = "hashed-secret",
            provider = AuthProvider.LOCAL,
            subscription = SubscriptionType.FREE,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now(),
        )

        val mockLoginUser = UserLogin(
            email = "some-string-like-email",
            password = "plain-secret",
        )

        every { userRepository.findByEmail(mockLoginUser.email) } returns mockUser
        every { jwtService.generateToken(any()) } returns "mocked-access-token"
        every { refreshTokenService.createRefreshToken(mockUser) } returns "mocked-refresh-token"
        every { passwordEncoder.matches(mockLoginUser.password, mockUser.passwordHash) } returns true


        val result = authService.loginUser(mockLoginUser)


        assertNotNull(result)
        assertEquals("mocked-access-token", result.accessToken)
        assertEquals("mocked-refresh-token", result.refreshToken)
        assertEquals("some-string-like-email", result.user.email)

        verify(exactly = 1) { userRepository.findByEmail(any()) }
        verify(exactly = 1) { passwordEncoder.matches(mockLoginUser.password, mockUser.passwordHash) }
    }

    @Test
    fun `should logout user successfully`(){
        val mockUser = User (
            id = UUID.randomUUID(),
            email = "some-string-like-email",
            fullName = "some-string-like-full name",
            passwordHash = "hashed-secret",
            provider = AuthProvider.LOCAL,
            subscription = SubscriptionType.FREE,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now(),
        )
        val email = "some-string-like-email"

        every { userRepository.findByEmail(email) } returns mockUser
        every { refreshTokenService.revokeAllUserTokens(mockUser) } just runs

        val result: Boolean = authService.logout(email)

        assertNotNull(result)
        assertEquals(true, result)

        verify(exactly = 1) { userRepository.findByEmail(email) }
        verify(exactly = 1) { refreshTokenService.revokeAllUserTokens(any()) }
    }

    @Test
    fun `should throw exception when registering with existing email`() {
        val email = "some-string-like-email"
        val mockUserRegister = UserRegister(
            email = "some-string-like-email",
            fullName = "some-string-like-full name",
            password = "some-string-like-password",
        )


        every { userRepository.existsByEmail(email) } returns true

        val exception = assertThrows<GraphQLException> {
            authService.registerUser(mockUserRegister)
        }

        verify(exactly = 0) { userRepository.save(any()) }
        assertEquals("User with this email already exists", exception.message)

    }

    @Test
    fun `should throw exception when login with incorrect password`() {
        val mockUser = User (
            id = UUID.randomUUID(),
            email = "some-string-like-email",
            fullName = "some-string-like-full name",
            passwordHash = "hashed-secret",
            provider = AuthProvider.LOCAL,
            subscription = SubscriptionType.FREE,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now(),
        )

        val mockLoginUser = UserLogin(
            email = "some-string-like-email",
            password = "plain-secret",
        )

        every { userRepository.findByEmail(mockLoginUser.email) } returns mockUser
        every { passwordEncoder.matches(mockLoginUser.password, mockUser.passwordHash) } returns false


        val exception = assertThrows<GraphQLException> {
            authService.loginUser(mockLoginUser)
        }



        verify(exactly = 1) { userRepository.findByEmail(any()) }
        verify(exactly = 1) { passwordEncoder.matches(mockLoginUser.password, mockUser.passwordHash) }
        assertEquals("Invalid credentials", exception.message)
    }

    @Test
    fun `should throw exception when user not found during local login`() {
        val mockLoginUser = UserLogin(
            email = "some-string-like-email",
            password = "plain-secret",
        )
        every { userRepository.findByEmail(any()) } returns null

        val exception = assertThrows<GraphQLException> {
            authService.loginUser(mockLoginUser)
        }

        verify(exactly = 1) { userRepository.findByEmail(any()) }
        verify(exactly = 0) { passwordEncoder.matches(any(), any()) }
        assertEquals("User with this email doesn't exist", exception.message)


    }


    @Test
    fun `should throw exception when trying to logout non existing user`() {
        val email = "some-string-like-email"

        every { userRepository.findByEmail(email) } returns null

        assertThrows<GraphQLException> {
            authService.logout(email)
        }

        verify(exactly = 1) { userRepository.findByEmail(email) }
        verify(exactly = 0) { refreshTokenService.revokeAllUserTokens(any()) }

    }

    @Test
    fun `should rotate refresh token successfully`() {
        val mockUser = User (
            id = UUID.randomUUID(),
            email = "some-string-like-email",
            fullName = "some-string-like-full name",
            passwordHash = "hashed-secret",
            provider = AuthProvider.LOCAL,
            subscription = SubscriptionType.FREE,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now(),
        )
        every { refreshTokenService.rotateRefreshToken(idToken) } returns Pair(mockUser, "some-string-like-token")
        every { jwtService.generateToken(mockUser) } returns "some-string-like-accessToken"

        val result = authService.refreshToken(idToken)

        assertNotNull(result)
        assertEquals(mockUser.email, result.user.email)
        assertEquals(result.accessToken, "some-string-like-accessToken")

        verify(exactly = 1) { jwtService.generateToken(mockUser) }
        verify(exactly = 1) { refreshTokenService.rotateRefreshToken(idToken) }
        verify(exactly = 0) { userRepository.findByEmail(any()) }

    }

    @Test
    fun `should throw exception when user found with google provider and try to login local`(){
        val mockUser = User (
            id = UUID.randomUUID(),
            email = "some-string-like-email",
            fullName = "some-string-like-full name",
            passwordHash = "hashed-secret",
            provider = AuthProvider.GOOGLE,
            subscription = SubscriptionType.FREE,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now(),
        )

        val mockLoginUser = UserLogin(
            email = "some-string-like-email",
            password = "plain-secret",
        )

        every { userRepository.findByEmail(mockLoginUser.email) } returns mockUser

        val exception = assertThrows<GraphQLException> {
            authService.loginUser(mockLoginUser)
        }



        verify(exactly = 1) { userRepository.findByEmail(any()) }
        verify(exactly = 0) { passwordEncoder.matches(mockLoginUser.password, mockUser.passwordHash) }
        verify(exactly = 0) { jwtService.generateToken(any()) }
        verify(exactly = 0) { refreshTokenService.createRefreshToken(any()) }
        assertEquals("Please login with ${mockUser.provider}", exception.message)
    }


}