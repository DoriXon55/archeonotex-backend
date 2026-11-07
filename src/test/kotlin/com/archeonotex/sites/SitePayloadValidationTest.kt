package com.archeonotex.sites

import com.archeonotex.sync.handlers.SiteSyncHandler
import io.mockk.mockk
import org.junit.jupiter.api.Test
import java.util.UUID
import kotlin.test.assertEquals


class SitePayloadValidationTest {

    private val handler = SiteSyncHandler(mockk(relaxed = true))
    private val user = UUID.randomUUID()

    private fun site(vararg changes: Pair<String, Any?>): Map<String, Any?> = mapOf<String, Any?>(
        "projectId" to UUID.randomUUID().toString(),
        "locality" to "Tczew",
        "name" to "Stare Miasto",
        "localityNumber" to "14",
        "azpArea" to "17-45",
        "azpNumber" to "80",
        "description" to null,
        "latitude" to 54.09,
        "longitude" to 18.78,
        "deletedAt" to null,
        "createdAt" to "2026-11-01T10:00:00Z",
        "updatedAt" to "2026-11-01T10:00:00Z",
    ) + changes

    @Test
    fun `missing locality`() = assertEquals("MISSING:locality", handler.validate(user, site() - "locality"))

    @Test
    fun `blank locality`() = assertEquals("BLANK:locality", handler.validate(user, site("locality" to "  ")))

    @Test
    fun `site number longer than the limit`() =
        assertEquals("TOO_LONG:localityNumber", handler.validate(user, site("localityNumber" to "x".repeat(21))))

    @Test
    fun `AZP number sent as a number instead of text`() =
        assertEquals("NOT_TEXT:azpNumber", handler.validate(user, site("azpNumber" to 80)))

    @Test
    fun `project id that is not a UUID`() = assertEquals("NOT_UUID:projectId", handler.validate(user, site("projectId" to "abc")))

    @Test
    fun `longitude outside -180 to 180`() = assertEquals("OUT_OF_RANGE:longitude", handler.validate(user, site("longitude" to 181.0)))
}