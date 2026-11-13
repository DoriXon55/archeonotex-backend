package com.archeonotex.user

import com.archeonotex.IntegrationTest
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.test.web.servlet.delete
import java.util.UUID
import kotlin.test.assertEquals

class AccountDeletionIntegrationTest : IntegrationTest() {

    private val device = UUID.randomUUID()

    private val userTables = listOf(
        "projects", "sites", "notes", "artifacts", "reminders", "note_photos", "artifact_photos",
        "refresh_tokens", "sync_state", "sync_ops",
    )

    @Test
    fun `U1 deleting my account removes all my data and leaves other users untouched`() {
        val me = createUser()
        val other = createUser()
        createProjectSiteAndNote(me)
        createProjectSiteAndNote(other)
        addRefreshToken(me)
        addRefreshToken(other)

        val response = deleteMe(tokenFor(me))

        assertEquals(204, response.status)
        assertEquals(0L, countUsers(me))
        for (table in userTables) assertEquals(0L, count(table, me), "zostały dane w $table")
        assertEquals(1L, countUsers(other))
        assertEquals(1L, count("projects", other))
        assertEquals(1L, count("notes", other))
        assertEquals(1L, count("refresh_tokens", other))
    }

    @Test
    fun `U2 deleting an account that is already gone is still 204`() {
        val me = createUser()
        val token = tokenFor(me)

        assertEquals(204, deleteMe(token).status)
        assertEquals(204, deleteMe(token).status)
    }

    @Test
    fun `U3 without an access token the account cannot be deleted`() {
        val me = createUser()

        assertEquals(401, deleteMe(token = null).status)
        assertEquals(1L, countUsers(me))
    }

    private fun createProjectSiteAndNote(user: UUID) {
        val token = tokenFor(user)
        val projectId = UUID.randomUUID()
        val siteId = UUID.randomUUID()
        val results = push(
            token, device,
            op("project", projectId, "CREATE", 0, projectPayload()),
            op("site", siteId, "CREATE", 0, sitePayload(projectId)),
            op("note", UUID.randomUUID(), "CREATE", 0, notePayload(siteId)),
        )
        assertEquals(listOf("APPLIED", "APPLIED", "APPLIED"), results.map { it.status })
    }

    private fun addRefreshToken(user: UUID) {
        jdbc.sql("INSERT INTO refresh_tokens (id, user_id, token_hash, expires_at) VALUES (:id, :user, :hash, now() + interval '30 days')")
            .param("id", UUID.randomUUID())
            .param("user", user)
            .param("hash", "hash-$user")
            .update()
    }

    private fun deleteMe(token: String?): MockHttpServletResponse =
        mockMvc.delete("/users/me") {
            if (token != null) header(HttpHeaders.AUTHORIZATION, "Bearer $token")
        }.andReturn().response

    private fun countUsers(id: UUID): Long =
        jdbc.sql("SELECT COUNT(*) FROM users WHERE id = :id").param("id", id)
            .query(Long::class.javaObjectType).single()

    private fun count(table: String, user: UUID): Long =
        jdbc.sql("SELECT COUNT(*) FROM $table WHERE user_id = :user").param("user", user)
            .query(Long::class.javaObjectType).single()
}