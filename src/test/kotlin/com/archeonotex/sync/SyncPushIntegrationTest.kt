package com.archeonotex.sync

import com.archeonotex.IntegrationTest
import com.archeonotex.NOW
import com.archeonotex.common.config.SyncProtocol
import org.junit.jupiter.api.Test
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue


class SyncPushIntegrationTest : IntegrationTest() {

    private val deviceA = UUID.randomUUID()
    private val deviceB = UUID.randomUUID()

    @Test
    fun `S1 Flyway created the schema from all migrations`() {
        val applied = jdbc.sql("SELECT COUNT(*) FROM flyway_schema_history WHERE success")
            .query(Long::class.javaObjectType).single()
        assertTrue(applied >= 9, "wykonane migracje: $applied")

        for (table in listOf("users", "projects", "sites", "notes", "artifacts", "reminders", "note_photos", "artifact_photos", "sync_state", "sync_ops")) {
            val exists = jdbc.sql("SELECT to_regclass(:name) IS NOT NULL").param("name", "public.$table")
                .query(Boolean::class.javaObjectType).single()
            assertTrue(exists, "brak tabeli $table")
        }
    }

    @Test
    fun `S2 a new record is APPLIED with version 1, gets a change number and a row in sync_ops`() {
        val user = createUser()
        val projectId = UUID.randomUUID()
        val opId = UUID.randomUUID()

        val result = push(tokenFor(user), deviceA, op("project", projectId, "CREATE", 0, projectPayload(), opId)).single()

        assertEquals("APPLIED", result.status)
        assertEquals(1L, result.version)

        val row = jdbc.sql("SELECT version, change_seq, last_op_id FROM projects WHERE id = :id").param("id", projectId)
            .query { rs, _ -> Triple(rs.getLong("version"), rs.getLong("change_seq"), rs.getObject("last_op_id", UUID::class.java)) }
            .single()
        assertEquals(Triple(1L, 1L, opId), row)

        val syncOp = jdbc.sql("SELECT status, version, device_id FROM sync_ops WHERE op_id = :op AND user_id = :user")
            .param("op", opId).param("user", user)
            .query { rs, _ -> Triple(rs.getString("status"), rs.getLong("version"), rs.getObject("device_id", UUID::class.java)) }
            .single()
        assertEquals(Triple("APPLIED", 1L, deviceA), syncOp)

        val counter = jdbc.sql("SELECT last_change_seq FROM sync_state WHERE user_id = :user").param("user", user)
            .query(Long::class.javaObjectType).single()
        assertEquals(1L, counter)
    }

    @Test
    fun `S3 an edit from the current version is APPLIED, an edit from an old version is a CONFLICT`() {
        val user = createUser()
        val token = tokenFor(user)
        val projectId = UUID.randomUUID()
        push(token, deviceA, op("project", projectId, "CREATE", 0, projectPayload("Wersja 1")))

        val edit = push(token, deviceA, op("project", projectId, "UPDATE", 1, projectPayload("Wersja 2"))).single()
        assertEquals("APPLIED", edit.status)
        assertEquals(2L, edit.version)

        val stale = push(token, deviceB, op("project", projectId, "UPDATE", 1, projectPayload("Wersja z tabletu"))).single()
        assertEquals("CONFLICT", stale.status)
        val server = assertNotNull(stale.serverRecord, "CONFLICT musi nieść wersję serwera")
        assertEquals(2L, server.version)
        assertEquals("Wersja 2", server.payload["name"])
        assertEquals(2L, projectVersion(projectId))
    }

    @Test
    fun `S4 repeating the same operation returns the same result and does not create a second version`() {
        val user = createUser()
        val token = tokenFor(user)
        val projectId = UUID.randomUUID()
        val create = op("project", projectId, "CREATE", 0, projectPayload())

        val first = push(token, deviceA, create).single()
        val repeated = push(token, deviceA, create).single()

        assertEquals("APPLIED", repeated.status)
        assertEquals(first.version, repeated.version)
        assertEquals(1L, projectVersion(projectId))
        val opsCount = jdbc.sql("SELECT COUNT(*) FROM sync_ops WHERE user_id = :user").param("user", user)
            .query(Long::class.javaObjectType).single()
        assertEquals(1L, opsCount)
    }

    @Test
    fun `S5 a new edit after a lost answer from the same device is accepted, not a conflict`() {
        val user = createUser()
        val token = tokenFor(user)
        val projectId = UUID.randomUUID()
        push(token, deviceA, op("project", projectId, "CREATE", 0, projectPayload("Pierwsza wersja")))


        val next = push(token, deviceA, op("project", projectId, "CREATE", 0, projectPayload("Poprawiona wersja"))).single()

        assertEquals("APPLIED", next.status)
        assertEquals(2L, next.version)
        assertEquals(2L, projectVersion(projectId))
        val name = jdbc.sql("SELECT name FROM projects WHERE id = :id").param("id", projectId).query(String::class.java).single()
        assertEquals("Poprawiona wersja", name)
    }

    @Test
    fun `S6 one invalid operation is REJECTED and the rest of the batch is saved`() {
        val user = createUser()
        val missingSite = UUID.randomUUID()
        val badNote = op("note", UUID.randomUUID(), "CREATE", 0, notePayload(missingSite))
        val goodProject = op("project", UUID.randomUUID(), "CREATE", 0, projectPayload())

        val results = push(tokenFor(user), deviceA, badNote, goodProject)

        assertEquals("REJECTED", results[0].status)
        assertEquals("PARENT_MISSING", results[0].reason)
        assertEquals("APPLIED", results[1].status)
        assertEquals(1L, count("projects", user))
        assertEquals(0L, count("notes", user))
        assertEquals(1L, count("sync_ops", user))
    }

    @Test
    fun `S9 project, site and note keep the hierarchy, and a deleted site takes no new notes`() {
        val user = createUser()
        val token = tokenFor(user)
        val (projectId, siteId, noteId) = List(3) { UUID.randomUUID() }

        val orphan = push(token, deviceA, op("site", UUID.randomUUID(), "CREATE", 0, sitePayload(UUID.randomUUID()))).single()
        assertEquals("REJECTED", orphan.status)
        assertEquals("PARENT_MISSING", orphan.reason)

        val results = push(
            token, deviceA,
            op("project", projectId, "CREATE", 0, projectPayload()),
            op("site", siteId, "CREATE", 0, sitePayload(projectId)),
            op("note", noteId, "CREATE", 0, notePayload(siteId)),
        )
        assertEquals(listOf("APPLIED", "APPLIED", "APPLIED"), results.map { it.status })
        val noteSite = jdbc.sql("SELECT site_id FROM notes WHERE id = :id").param("id", noteId)
            .query { rs, _ -> rs.getObject("site_id", UUID::class.java) }.single()
        assertEquals(siteId, noteSite)

        push(token, deviceA, op("site", siteId, "DELETE", 1, sitePayload(projectId, deletedAt = NOW)))
        val late = push(token, deviceB, op("note", UUID.randomUUID(), "CREATE", 0, notePayload(siteId))).single()
        assertEquals("REJECTED", late.status)
        assertEquals("PARENT_DELETED", late.reason)
        val tombstone = push(token, deviceA, op("note", noteId, "DELETE", 1, notePayload(siteId, deletedAt = NOW))).single()
        assertEquals("APPLIED", tombstone.status)
    }

    @Test
    fun `S8 two simultaneous edits of the same version give one APPLIED and one CONFLICT`() {
        val user = createUser()
        val token = tokenFor(user)
        val pool = Executors.newFixedThreadPool(2)
        try {
            repeat(5) { round ->
                val projectId = UUID.randomUUID()
                push(token, deviceA, op("project", projectId, "CREATE", 0, projectPayload("Runda $round")))

                val start = CountDownLatch(1)
                val tasks = listOf(deviceA, deviceB).map { device ->
                    pool.submit(Callable {
                        start.await()
                        push(token, device, op("project", projectId, "UPDATE", 1, projectPayload("Edycja z $device"))).single().status
                    })
                }
                start.countDown()
                val statuses = tasks.map { it.get(30, TimeUnit.SECONDS) }.sorted()

                assertEquals(listOf("APPLIED", "CONFLICT"), statuses, "runda $round")
                assertEquals(2L, projectVersion(projectId))
            }
        } finally {
            pool.shutdownNow()
        }
    }

    @Test
    fun `S10 a push with more operations than the limit is refused with 413 and nothing is saved`() {
        val user = createUser()
        val token = tokenFor(user)
        val tooMany = (1..SyncProtocol.MAX_PUSH_OPERATIONS + 1).map {
            op("project", UUID.randomUUID(), "CREATE", 0, projectPayload(name = "Projekt $it"))
        }

        val response = pushRaw(token, deviceA, tooMany)

        assertEquals(413, response.status)
        assertTrue(response.getContentAsString(Charsets.UTF_8).contains("TOO_MANY_OPERATIONS"))
        assertEquals(0L, count("projects", user))
        assertEquals(0L, count("sync_ops", user))
    }

    private fun count(table: String, user: UUID): Long =
        jdbc.sql("SELECT COUNT(*) FROM $table WHERE user_id = :user").param("user", user)
            .query(Long::class.javaObjectType).single()
}