package com.archeonotex.auth

import com.archeonotex.auth.services.RefreshTokenService
import com.archeonotex.IntegrationTest
import com.archeonotex.JWT_SECRET
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.security.MessageDigest
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Date
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue


class SecurityIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var refreshTokens: RefreshTokenService

    private val device = UUID.randomUUID()


    @Test
    fun `B1 sync endpoints reject a missing, malformed or expired access token with 401`() {
        val user = createUser()
        val expired = Jwts.builder()
            .subject(user.toString())
            .issuedAt(Date.from(Instant.now().minus(2, ChronoUnit.HOURS)))
            .expiration(Date.from(Instant.now().minus(1, ChronoUnit.HOURS)))
            .signWith(Keys.hmacShaKeyFor(JWT_SECRET.toByteArray(Charsets.UTF_8)))
            .compact()

        for (token in listOf(null, "to-nie-jest-jwt", expired)) {
            assertEquals(401, pullRaw(token, cursor = null).status, "pull, token: $token")
            assertEquals(401, pushRaw(token, device, emptyList()).status, "push, token: $token")
        }
        assertEquals(200, pullRaw(tokenFor(user), cursor = null).status)
    }


    @Test
    fun `B2 login with an invalid Google ID token is rejected with 401`() {
        // Napis, który nie jest JWT, odpada przed jakimkolwiek połączeniem z Google.
        val response = postJson("/auth/google", token = null, body = mapOf("idToken" to "nieprawidlowy-token"))

        assertEquals(401, response.status)
    }


    @Test
    fun `B3 a refresh token works once, and not at all after logout`() {
        val user = createUser()

        val raw = refreshTokens.create(user)
        val first = postJson("/auth/refresh", token = null, body = mapOf("refreshToken" to raw))
        assertEquals(200, first.status)
        val issued = json.readValue(first.getContentAsString(Charsets.UTF_8), TokensJson::class.java)
        assertNotEquals(raw, issued.refreshToken) // rotacja: przy każdym odświeżeniu nowy token

        val reused = postJson("/auth/refresh", token = null, body = mapOf("refreshToken" to raw))
        assertEquals(401, reused.status) // stary token jest już zużyty

        val other = refreshTokens.create(user)
        val logout = postJson("/auth/logout", token = null, body = mapOf("refreshToken" to other))
        assertTrue(logout.status in 200..299, "logout: ${logout.status}")
        assertEquals(401, postJson("/auth/refresh", token = null, body = mapOf("refreshToken" to other)).status)
    }


    @Test
    fun `B4 a user cannot overwrite another user's record and does not see its data in the answer`() {
        val owner = createUser()
        val attacker = createUser()
        val projectId = UUID.randomUUID()
        push(tokenFor(owner), device, op("project", projectId, "CREATE", 0, projectPayload("Projekt właściciela")))

        val result = push(
            tokenFor(attacker), device,
            op("project", projectId, "UPDATE", 1, projectPayload("Przejęty")),
        ).single()

        assertEquals("REJECTED", result.status)
        assertEquals("NOT_OWNER", result.reason)
        assertNull(result.serverRecord)
        val (name, ownerId) = jdbc.sql("SELECT name, user_id FROM projects WHERE id = :id").param("id", projectId)
            .query { rs, _ -> rs.getString("name") to rs.getObject("user_id", UUID::class.java) }
            .single()
        assertEquals("Projekt właściciela", name)
        assertEquals(owner, ownerId)
        assertEquals(1L, projectVersion(projectId))
    }

    @Test
    fun `B5 pull returns only the changes of the logged in user`() {
        val owner = createUser()
        val other = createUser()
        push(tokenFor(owner), device, op("project", UUID.randomUUID(), "CREATE", 0, projectPayload()))

        assertTrue(pull(tokenFor(other), cursor = null).changes.isEmpty())
        assertEquals(1, pull(tokenFor(owner), cursor = null).changes.size)
    }


    @Test
    fun `B6 invalid cursor is 400 and an unsupported protocol version is 426`() {
        val token = tokenFor(createUser())

        assertEquals(400, pullRaw(token, cursor = "abc").status)
        assertEquals(400, pullRaw(token, cursor = "-1").status)
        assertEquals(426, pushRaw(token, device, emptyList(), protocol = 99).status)
    }

    @Test
    fun `B6 a too long value is REJECTED with a reason instead of a server error`() {
        val token = tokenFor(createUser())

        val result = push(token, device, op("project", UUID.randomUUID(), "CREATE", 0, projectPayload("x".repeat(300)))).single()

        assertEquals("REJECTED", result.status)
        assertEquals("TOO_LONG:name", result.reason)
    }

    @Test
    fun `B6 text that looks like SQL is stored literally`() {
        val user = createUser()
        val projectId = UUID.randomUUID()
        val text = "Robert'); DROP TABLE projects; --"

        val result = push(tokenFor(user), device, op("project", projectId, "CREATE", 0, projectPayload(text))).single()

        assertEquals("APPLIED", result.status)
        val stored = jdbc.sql("SELECT name FROM projects WHERE id = :id").param("id", projectId).query(String::class.java).single()
        assertEquals(text, stored)
    }


    @Test
    fun `B7 the database keeps only a SHA-256 hash of the refresh token`() {
        val user = createUser()
        val raw = refreshTokens.create(user)

        val stored = jdbc.sql("SELECT token_hash FROM refresh_tokens WHERE user_id = :user").param("user", user)
            .query(String::class.java).single()

        assertNotEquals(raw, stored)
        assertEquals(sha256Hex(raw), stored)
    }

    private fun sha256Hex(text: String): String =
        MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
}

@JsonIgnoreProperties(ignoreUnknown = true)
data class TokensJson(val accessToken: String, val refreshToken: String)