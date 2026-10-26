package com.archeonotex.reminders

import com.archeonotex.sync.dto.SyncRecord
import com.archeonotex.sync.handlers.ChangedRecord
import com.archeonotex.sync.handlers.PayloadReader
import com.archeonotex.sync.handlers.StoredRecord
import com.archeonotex.sync.handlers.SyncEntityHandler
import com.archeonotex.sync.handlers.WriteMeta
import com.archeonotex.sync.handlers.instant
import com.archeonotex.sync.handlers.instantOrNull
import com.archeonotex.sync.handlers.longOrNull
import com.archeonotex.sync.handlers.toDb
import com.archeonotex.sync.handlers.toDbOrNull
import com.archeonotex.sync.handlers.uuid
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import java.sql.ResultSet
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Sync handler for the "reminders" table (entityType "reminder").
 */
@Component
class ReminderSyncHandler(private val jdbc: JdbcClient) : SyncEntityHandler {

    override val entityType = "reminder"

    private data class Values(
        val projectId: UUID,
        val title: String,
        val description: String?,
        val type: String,
        val remindAt: LocalDate,
        val daysBefore: Long?,
        val isDismissed: Boolean,
        val deletedAt: Instant?,
        val createdAt: Instant,
        val updatedAt: Instant,
    )

    private fun read(record: Map<String, Any?>): Pair<Values?, String?> {
        val r = PayloadReader(record)
        val projectId = r.uuid("projectId", required = true)
        val title = r.text("title", required = true, maxLength = 255)
        val description = r.text("description", maxLength = 5000)
        val type = r.text("type", required = true)
        val remindAt = r.date("remindAt", required = true)
        val daysBefore = r.integer("daysBefore", min = 0, max = 3650)
        val isDismissed = r.bool("isDismissed", required = true)
        val deletedAt = r.instant("deletedAt")
        val createdAt = r.instant("createdAt", required = true)
        val updatedAt = r.instant("updatedAt", required = true)

        r.firstError?.let { return null to it }
        if (type !in TYPES) return null to "INVALID:type"
        return Values(
            projectId = projectId!!, title = title!!, description = description, type = type!!,
            remindAt = remindAt!!, daysBefore = daysBefore, isDismissed = isDismissed!!, deletedAt = deletedAt,
            createdAt = createdAt!!, updatedAt = updatedAt!!,
        ) to null
    }

    override fun validate(userId: UUID, record: Map<String, Any?>): String? {
        val (values, error) = read(record)
        if (error != null) return error
        values!!

        val parentDeleted: Boolean = jdbc.sql(
            "SELECT deleted_at IS NOT NULL AS deleted FROM projects WHERE id = :projectId AND user_id = :userId",
        )
            .param("projectId", values.projectId)
            .param("userId", userId)
            .query { rs, _ -> rs.getBoolean("deleted") }
            .optional()
            .orElse(null)
            ?: return "PARENT_MISSING"
        if (parentDeleted && values.deletedAt == null) return "PARENT_DELETED"

        return null
    }

    override fun insert(userId: UUID, entityId: UUID, record: Map<String, Any?>, meta: WriteMeta) {
        val values = requireNotNull(read(record).first) { "validate() must pass before insert()" }
        jdbc.sql(
            """
            INSERT INTO reminders (
                id, user_id, project_id, title, description, type, remind_at, days_before, is_dismissed,
                deleted_at, created_at, updated_at, version, change_seq, last_op_id
            ) VALUES (
                :id, :userId, :projectId, :title, :description, :type, :remindAt, :daysBefore, :isDismissed,
                :deletedAt, :createdAt, :updatedAt, :version, :changeSeq, :opId
            )
            """.trimIndent(),
        )
            .params(toParams(values))
            .param("id", entityId)
            .param("userId", userId)
            .param("version", meta.version)
            .param("changeSeq", meta.changeSeq)
            .param("opId", meta.opId)
            .update()
    }

    override fun update(userId: UUID, entityId: UUID, record: Map<String, Any?>, meta: WriteMeta) {
        val values = requireNotNull(read(record).first) { "validate() must pass before update()" }
        val rows = jdbc.sql(
            """
            UPDATE reminders SET
                project_id = :projectId, title = :title, description = :description, type = :type,
                remind_at = :remindAt, days_before = :daysBefore, is_dismissed = :isDismissed,
                deleted_at = :deletedAt, created_at = :createdAt, updated_at = :updatedAt,
                version = :version, change_seq = :changeSeq, last_op_id = :opId
            WHERE id = :id AND user_id = :userId
            """.trimIndent(),
        )
            .params(toParams(values))
            .param("id", entityId)
            .param("userId", userId)
            .param("version", meta.version)
            .param("changeSeq", meta.changeSeq)
            .param("opId", meta.opId)
            .update()
        check(rows == 1) { "Reminder $entityId of user $userId was not updated" }
    }

    override fun load(entityId: UUID): StoredRecord? =
        jdbc.sql("SELECT $COLUMNS FROM reminders WHERE id = :id")
            .param("id", entityId)
            .query { rs, _ ->
                StoredRecord(
                    ownerId = rs.uuid("user_id"),
                    lastOpId = rs.getObject("last_op_id", UUID::class.java),
                    record = toSyncRecord(rs),
                )
            }
            .optional()
            .orElse(null)

    override fun changesSince(userId: UUID, afterSeq: Long, limit: Int): List<ChangedRecord> =
        jdbc.sql(
            """
            SELECT $COLUMNS FROM reminders
            WHERE user_id = :userId AND change_seq > :afterSeq
            ORDER BY change_seq
            LIMIT :limit
            """.trimIndent(),
        )
            .param("userId", userId)
            .param("afterSeq", afterSeq)
            .param("limit", limit)
            .query { rs, _ -> ChangedRecord(changeSeq = rs.getLong("change_seq"), record = toSyncRecord(rs)) }
            .list()

    private fun toParams(v: Values): Map<String, Any?> = mapOf(
        "projectId" to v.projectId,
        "title" to v.title,
        "description" to v.description,
        "type" to v.type,
        "remindAt" to v.remindAt,
        "daysBefore" to v.daysBefore?.toInt(),
        "isDismissed" to v.isDismissed,
        "deletedAt" to v.deletedAt.toDbOrNull(),
        "createdAt" to v.createdAt.toDb(),
        "updatedAt" to v.updatedAt.toDb(),
    )

    private fun toSyncRecord(rs: ResultSet): SyncRecord {
        val deletedAt = rs.instantOrNull("deleted_at")
        return SyncRecord(
            entityType = entityType,
            entityId = rs.uuid("id"),
            version = rs.getLong("version"),
            deleted = deletedAt != null,
            payload = mapOf(
                "projectId" to rs.uuid("project_id").toString(),
                "title" to rs.getString("title"),
                "description" to rs.getString("description"),
                "type" to rs.getString("type"),
                "remindAt" to rs.getObject("remind_at", LocalDate::class.java).toString(),
                "daysBefore" to rs.longOrNull("days_before"),
                "isDismissed" to rs.getBoolean("is_dismissed"),
                "deletedAt" to deletedAt?.toString(),
                "createdAt" to rs.instant("created_at").toString(),
                "updatedAt" to rs.instant("updated_at").toString(),
            ),
        )
    }

    private companion object {
        val TYPES = setOf("PERMIT_EXPIRY", "REPORT_DEADLINE", "CUSTOM")

        const val COLUMNS =
            "id, user_id, project_id, title, description, type, remind_at, days_before, is_dismissed, deleted_at, " +
                    "created_at, updated_at, version, change_seq, last_op_id"
    }
}