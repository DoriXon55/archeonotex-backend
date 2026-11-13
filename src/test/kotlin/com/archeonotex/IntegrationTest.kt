package com.archeonotex

import com.archeonotex.auth.services.JwtService
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import tools.jackson.databind.json.JsonMapper
import java.util.UUID
import kotlin.test.assertEquals

const val JWT_SECRET = "test-secret-for-integration-tests-0123456789"

const val NOW = "2026-11-01T10:00:00Z"

@SpringBootTest(
    properties = [
        "app.google.client-id=test-client-id.apps.googleusercontent.com",
        "app.jwt.secret=$JWT_SECRET",
        "spring.datasource.username=test",
        "spring.datasource.password=test",
        "management.server.port=-1",
    ],
)
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class)
abstract class IntegrationTest {

    @Autowired
    protected lateinit var mockMvc: MockMvc

    @Autowired
    protected lateinit var jdbc: JdbcClient

    @Autowired
    protected lateinit var json: JsonMapper

    @Autowired
    protected lateinit var jwtService: JwtService

    @BeforeEach
    fun cleanDatabase() {
        jdbc.sql("TRUNCATE users CASCADE").update()
    }


    protected fun createUser(): UUID {
        val id = UUID.randomUUID()
        jdbc.sql("INSERT INTO users (id, google_sub, email, full_name) VALUES (:id, :sub, :email, 'Użytkownik testowy')")
            .param("id", id)
            .param("sub", "google-sub-$id")
            .param("email", "$id@example.com")
            .update()
        return id
    }

    protected fun tokenFor(userId: UUID): String = jwtService.generateAccessToken(userId)

    protected fun projectPayload(name: String = "Projekt testowy", deletedAt: String? = null): Map<String, Any?> = mapOf(
        "name" to name,
        "description" to "Badania ratownicze",
        "permitNumber" to "WKZ.5161.123.2026",
        "permitIssuedAt" to "2026-05-04",
        "permitExpiresAt" to "2026-12-31",
        "reportDeadlineAt" to "2027-01-31",
        "latitude" to 50.0647,
        "longitude" to 19.9450,
        "locationName" to "Kraków",
        "isArchived" to false,
        "deletedAt" to deletedAt,
        "createdAt" to NOW,
        "updatedAt" to NOW,
    )

    protected fun sitePayload(projectId: UUID, localityNumber: String? = "45", deletedAt: String? = null): Map<String, Any?> = mapOf(
        "projectId" to projectId.toString(),
        "locality" to "Kraków",
        "name" to null,
        "localityNumber" to localityNumber,
        "azpArea" to "102-56",
        "azpNumber" to "45",
        "description" to null,
        "latitude" to 50.0647,
        "longitude" to 19.9450,
        "deletedAt" to deletedAt,
        "createdAt" to NOW,
        "updatedAt" to NOW,
    )

    protected fun notePayload(siteId: UUID, title: String = "Notatka z wykopu", deletedAt: String? = null): Map<String, Any?> = mapOf(
        "siteId" to siteId.toString(),
        "title" to title,
        "content" to "Warstwa humusu",
        "latitude" to null,
        "longitude" to null,
        "altitude" to null,
        "recordedAt" to NOW,
        "deletedAt" to deletedAt,
        "createdAt" to NOW,
        "updatedAt" to NOW,
    )

    protected fun op(
        entityType: String,
        entityId: UUID,
        operation: String,
        baseVersion: Long,
        payload: Map<String, Any?>,
        opId: UUID = UUID.randomUUID(),
    ): Map<String, Any?> = mapOf(
        "opId" to opId.toString(),
        "entityType" to entityType,
        "entityId" to entityId.toString(),
        "operation" to operation,
        "baseVersion" to baseVersion,
        "payload" to payload,
    )

    // ------------------------------------------------------------------------------------------------ HTTP

    protected fun pushRaw(token: String?, deviceId: UUID, ops: List<Map<String, Any?>>, protocol: Int = 1): MockHttpServletResponse =
        postJson("/sync/push", token, mapOf("protocol" to protocol, "deviceId" to deviceId.toString(), "operations" to ops))

    protected fun push(token: String, deviceId: UUID, vararg ops: Map<String, Any?>): List<PushResultJson> {
        val response = pushRaw(token, deviceId, ops.toList())
        assertEquals(200, response.status, response.getContentAsString(Charsets.UTF_8))
        return json.readValue(response.getContentAsString(Charsets.UTF_8), PushResponseJson::class.java).results
    }

    protected fun pullRaw(token: String?, cursor: String?, limit: Int = 200): MockHttpServletResponse =
        postJson("/sync/pull", token, mapOf("protocol" to 1, "cursor" to cursor, "limit" to limit))

    protected fun pull(token: String, cursor: String?, limit: Int = 200): PullResponseJson {
        val response = pullRaw(token, cursor, limit)
        assertEquals(200, response.status, response.getContentAsString(Charsets.UTF_8))
        return json.readValue(response.getContentAsString(Charsets.UTF_8), PullResponseJson::class.java)
    }

    protected fun postJson(path: String, token: String?, body: Any): MockHttpServletResponse =
        mockMvc.post(path) {
            contentType = MediaType.APPLICATION_JSON
            content = json.writeValueAsString(body)
            if (token != null) header(HttpHeaders.AUTHORIZATION, "Bearer $token")
        }.andReturn().response

    protected fun projectVersion(id: UUID): Long =
        jdbc.sql("SELECT version FROM projects WHERE id = :id").param("id", id).query(Long::class.javaObjectType).single()
}


@JsonIgnoreProperties(ignoreUnknown = true)
data class PushResponseJson(val results: List<PushResultJson>)

@JsonIgnoreProperties(ignoreUnknown = true)
data class PushResultJson(
    val opId: String,
    val status: String,
    val version: Long? = null,
    val reason: String? = null,
    val serverRecord: SyncRecordJson? = null,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class SyncRecordJson(
    val entityType: String,
    val entityId: String,
    val version: Long,
    val deleted: Boolean,
    val payload: Map<String, Any?>,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class PullResponseJson(
    val changes: List<SyncRecordJson>,
    val nextCursor: String,
    val hasMore: Boolean,
    val resyncRequired: Boolean = false,
)