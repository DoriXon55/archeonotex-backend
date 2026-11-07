package com.archeonotex.sync

import com.archeonotex.IntegrationTest
import com.archeonotex.NOW
import org.junit.jupiter.api.Test
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue


class SyncPullIntegrationTest : IntegrationTest() {

    private val device = UUID.randomUUID()

    @Test
    fun `S7 changes come in change_seq order in pages, with tombstones and a cursor`() {
        val user = createUser()
        val token = tokenFor(user)
        val (p1, p2, p3) = List(3) { UUID.randomUUID() }

        push(
            token, device,
            op("project", p1, "CREATE", 0, projectPayload("P1")),
            op("project", p2, "CREATE", 0, projectPayload("P2")),
            op("project", p3, "CREATE", 0, projectPayload("P3")),
        )
        push(token, device, op("project", p1, "DELETE", 1, projectPayload("P1", deletedAt = NOW)))

        val page1 = pull(token, cursor = null, limit = 2)
        assertEquals(listOf(p2.toString(), p3.toString()), page1.changes.map { it.entityId })
        assertTrue(page1.hasMore)
        assertEquals("3", page1.nextCursor)

        val page2 = pull(token, cursor = page1.nextCursor, limit = 2)
        val tombstone = page2.changes.single()
        assertEquals(p1.toString(), tombstone.entityId)
        assertTrue(tombstone.deleted)
        assertEquals(2L, tombstone.version)
        assertFalse(page2.hasMore)
        assertEquals("4", page2.nextCursor)

        val page3 = pull(token, cursor = page2.nextCursor, limit = 2)
        assertTrue(page3.changes.isEmpty())
        assertEquals("4", page3.nextCursor)
    }

    @Test
    fun `S7 a cursor from the future asks the phone to download everything again`() {
        val user = createUser()
        val token = tokenFor(user)
        push(token, device, op("project", UUID.randomUUID(), "CREATE", 0, projectPayload()))

        val response = pull(token, cursor = "999")

        assertTrue(response.resyncRequired)
        assertTrue(response.changes.isEmpty())
        assertEquals("0", response.nextCursor)
    }
}