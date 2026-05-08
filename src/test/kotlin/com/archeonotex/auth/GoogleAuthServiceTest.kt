package com.archeonotex.auth

import com.archeonotex.auth.services.GoogleAuthService
import com.archeonotex.common.enums.AuthProvider
import com.archeonotex.user.models.User
import com.archeonotex.user.repositories.UserRepository
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.util.UUID
import kotlin.test.assertEquals


@ExtendWith(MockKExtension::class)
class GoogleAuthServiceTest {
    @InjectMockKs
    private lateinit var googleAuthService: GoogleAuthService

    @MockK
    private lateinit var userRepository: UserRepository

    @MockK
    private lateinit var verifier: GoogleIdTokenVerifier

    @InjectMockKs
    private var idToken: String = "id-token"


    @Test
    fun `should return existing user when login via google`() {

        val expectedEmail = "some-string-like-email"

        val mockGoogleToken = mockk<GoogleIdToken>()
        val googlePayload = GoogleIdToken.Payload().apply {
            email = expectedEmail
            set("name", "Indiana Jones")
            subject = "google-user-id-123"
        }

        every { verifier.verify(idToken) } returns mockGoogleToken
        every { mockGoogleToken.payload } returns googlePayload

        val existingUser = User (
            id = UUID.randomUUID(),
            email = expectedEmail,
            fullName = "Indiana Jones",
            provider = AuthProvider.GOOGLE
        )

        every { userRepository.findByEmail(expectedEmail) } returns existingUser

        val result = googleAuthService.verifyAndGetUser(idToken)

        assertEquals(expectedEmail, result.email)
        assertEquals(AuthProvider.GOOGLE, result.provider)

        verify(exactly = 0) { userRepository.save(any()) }
    }

    @Test
    fun `should create and return new user when login via google for the first time`() {



        val expectedEmail = "some-string-like-email"

        val mockGoogleToken = mockk<GoogleIdToken>()
        val googlePayload = GoogleIdToken.Payload().apply {
            email = expectedEmail
            set("name", "Indiana Jones")
            subject = "google-user-id-123"
        }

        every { verifier.verify(idToken) } returns mockGoogleToken
        every { mockGoogleToken.payload } returns googlePayload

        every { userRepository.findByEmail(expectedEmail) } returns null
        every { userRepository.save(any()) } answers { firstArg() }

        val result = googleAuthService.verifyAndGetUser(idToken)

        assertEquals(expectedEmail, result.email)
        verify(exactly = 1) { userRepository.save(any()) }
    }


}