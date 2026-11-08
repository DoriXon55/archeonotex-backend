package com.archeonotex.common.jobs

import com.archeonotex.IntegrationTest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.util.UUID
import kotlin.test.assertEquals


class CleanupJobIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var cleanupJob: CleanupJob

    @Test
    fun `M1 cleanup removes old sync_ops and expired refresh tokens and keeps recent ones`() {
        val user = createUser()
        val keptOp = addSyncOp(user, daysAgo = 10)
        addSyncOp(user, daysAgo = CleanupJob.SYNC_OPS_RETENTION_DAYS + 1)
        addRefreshToken(user, "valid", expiresInDays = 30)
        addRefreshToken(user, "expired", expiresInDays = -1)

        cleanupJob.cleanUp()

        val ops = jdbc.sql("SELECT op_id FROM sync_ops WHERE user_id = :user").param("user", user)
            .query(UUID::class.java).list()
        assertEquals(listOf(keptOp), ops)
        val tokens = jdbc.sql("SELECT token_hash FROM refresh_tokens WHERE user_id = :user").param("user", user)
            .query(String::class.java).list()
        assertEquals(listOf("valid"), tokens)
    }

    private fun addSyncOp(user: UUID, daysAgo: Int): UUID {
        val opId = UUID.randomUUID()
        jdbc.sql(
            """
            INSERT INTO sync_ops (op_id, user_id, device_id, entity_type, entity_id, status, version, created_at)
            VALUES (:op, :user, :device, 'project', :entity, 'APPLIED', 1, now() - (:days * interval '1 day'))
            """.trimIndent(),
        )
            .param("op", opId)
            .param("user", user)
            .param("device", UUID.randomUUID())
            .param("entity", UUID.randomUUID())
            .param("days", daysAgo)
            .update()
        return opId
    }

    private fun addRefreshToken(user: UUID, hash: String, expiresInDays: Int) {
        jdbc.sql("INSERT INTO refresh_tokens (id, user_id, token_hash, expires_at) VALUES (:id, :user, :hash, now() + (:days * interval '1 day'))")
            .param("id", UUID.randomUUID())
            .param("user", user)
            .param("hash", hash)
            .param("days", expiresInDays)
            .update()
    }
}