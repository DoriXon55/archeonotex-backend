package com.archeonotex.auth

import com.archeonotex.auth.services.JwtService
import com.archeonotex.common.enums.AuthProvider
import com.archeonotex.user.models.User
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import java.util.UUID
import kotlin.test.assertEquals

class JwtServiceTest {

    private val secret = "ToJestBardzoTajnyKluczDoTestowaniaJWT123456789!"
    private val expiration = 900L

    private val jwtService = JwtService(secret, expiration)

    private val mockUser = User(
        id = UUID.randomUUID(),
        email = "archeolog@test.com",
        fullName = "Indiana Jones",
        provider = AuthProvider.LOCAL
    )

    @Test
    fun `should return false when token is expired`(){
        val jwtService = JwtService(secret, -10L)

        val token = jwtService.generateToken(mockUser)

        val result = jwtService.isValid(token)

        assertFalse(result)

    }


    @Test
    fun `should generate token from user data`(){
        val token = jwtService.generateToken(mockUser)

        assertNotNull(token)
        assertEquals(3, token.split(".").size)
    }

    @Test
    fun `should extract email from token`(){
        val token = jwtService.generateToken(mockUser)
        val result = jwtService.extractEmail(token)

        assertNotNull(result)
        assertEquals(mockUser.email, result)
    }

    @Test
    fun `should return true when token is valid`(){
        val token = jwtService.generateToken(mockUser)

        val result = jwtService.isValid(token)

        assertTrue(result)
    }

    @Test
    fun `should return false when token is malformed`(){
        val badToken = "nice-false-token"
        val token = jwtService.isValid(badToken)

        assertFalse(token)
    }




}