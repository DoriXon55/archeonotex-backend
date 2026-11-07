package com.archeonotex.projects

import com.archeonotex.sync.handlers.ProjectSyncHandler
import io.mockk.mockk
import org.junit.jupiter.api.Test
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNull


class ProjectPayloadValidationTest {

    private val handler = ProjectSyncHandler(mockk(relaxed = true))
    private val user = UUID.randomUUID()

    private fun project(vararg changes: Pair<String, Any?>): Map<String, Any?> = mapOf<String, Any?>(
        "name" to "Kraków, ul. Długa 5",
        "description" to null,
        "permitNumber" to null,
        "permitIssuedAt" to "2026-05-04",
        "permitExpiresAt" to null,
        "reportDeadlineAt" to null,
        "latitude" to 50.06,
        "longitude" to 19.94,
        "locationName" to null,
        "isArchived" to false,
        "deletedAt" to null,
        "createdAt" to "2026-11-01T10:00:00Z",
        "updatedAt" to "2026-11-01T10:00:00Z",
    ) + changes

    @Test
    fun `a complete project passes`() = assertNull(handler.validate(user, project()))

    @Test
    fun `missing name`() = assertEquals("MISSING:name", handler.validate(user, project() - "name"))

    @Test
    fun `blank name`() = assertEquals("BLANK:name", handler.validate(user, project("name" to "   ")))

    @Test
    fun `name longer than the column`() = assertEquals("TOO_LONG:name", handler.validate(user, project("name" to "x".repeat(256))))

    @Test
    fun `latitude outside -90 to 90`() = assertEquals("OUT_OF_RANGE:latitude", handler.validate(user, project("latitude" to 91.0)))

    @Test
    fun `date that is not ISO-8601`() = assertEquals("NOT_INSTANT:createdAt", handler.validate(user, project("createdAt" to "wczoraj")))

    @Test
    fun `flag that is not a boolean`() = assertEquals("NOT_BOOLEAN:isArchived", handler.validate(user, project("isArchived" to "tak")))
}