package com.archeonotex.auth

import com.archeonotex.auth.services.GoogleAuthService
import com.archeonotex.auth.services.GoogleIdentity
import com.archeonotex.common.errors.InvalidCredentialsException
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNull
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import kotlin.test.assertEquals

@ExtendWith(MockKExtension::class)
class GoogleAuthServiceTest {
    @MockK private lateinit var verifier: GoogleIdTokenVerifier
    @InjectMockKs private lateinit var service: GoogleAuthService

    private fun googleToken(verified: Boolean? = true, name: String? = "Anna Nowak"): GoogleIdToken {
        val payload = GoogleIdToken.Payload().apply {
            subject = "google-sub-123"
            email = "anna@example.com"
            emailVerified = verified
            if (name != null) set("name", name)
        }
        val token = mockk<GoogleIdToken>()
        every { token.payload } returns payload
        return token
    }

    @Test
    fun `returns identity for a valid token`() {
        every { verifier.verify("good") } returns googleToken()
        assertEquals(GoogleIdentity("google-sub-123", "anna@example.com", "Anna Nowak"), service.verify("good"))
    }

    @Test
    fun `rejects a token Google does not accept`() {
        every { verifier.verify("bad") } returns null
        assertThrows<InvalidCredentialsException> { service.verify("bad") }
    }

    @Test
    fun `rejects an unverified e-mail`() {
        every { verifier.verify("t") } returns googleToken(verified = false)
        assertThrows<InvalidCredentialsException> { service.verify("t") }
    }

    @Test
    fun `missing name gives null full name`() {
        every { verifier.verify("t") } returns googleToken(name = null)
        assertNull(service.verify("t").fullName)
    }
}