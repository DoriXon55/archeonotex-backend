package com.archeonotex.notes

import com.archeonotex.sync.dto.SyncRecord
import com.archeonotex.sync.handlers.ChangedRecord
import com.archeonotex.sync.handlers.PayloadReader
import com.archeonotex.sync.handlers.StoredRecord
import com.archeonotex.sync.handlers.SyncEntityHandler
import com.archeonotex.sync.handlers.WriteMeta
import com.archeonotex.sync.handlers.doubleOrNull
import com.archeonotex.sync.handlers.instant
import com.archeonotex.sync.handlers.instantOrNull
import com.archeonotex.sync.handlers.toDb
import com.archeonotex.sync.handlers.toDbOrNull
import com.archeonotex.sync.handlers.toDecimal
import com.archeonotex.sync.handlers.uuid
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID

/**
 * Sync handler for the "notes" table (entityType "note").
 */
@Component
class NoteSyncHandler(private val jdbc: JdbcClient) : SyncEntityHandler {

    override val entityType = "note"

    private data class Values(
        val projectId: UUID,
        val title: String,
        val content: String?,
        val latitude: Double?,
        val longitude: Double?,
        val altitude: Double?,
        val recordedAt: Instant,
        val deletedAt: Instant?,
        val createdAt: Instant,
        val updatedAt: Instant,
    )

    private fun read(record: Map<String, Any?>): Pair<Values?, String?> {
        val r = PayloadReader(record)
        val projectId = r.uuid("projectId", required = true)
        val title = r.text("title", required = true, maxLength = 255)
        val content = r.text("content", maxLength = 100_000)
        val latitude = r.number("latitude", min = -90.0, max = 90.0)
        val longitude = r.number("longitude", min = -180.0, max = 180.0)
        val altitude = r.number("altitude", min = -1_000.0, max = 10_000.0) // metres above sea level
        val recordedAt = r.instant("recordedAt", required = true)
        val deletedAt = r.instant("deletedAt")
        val createdAt = r.instant("createdAt", required = true)
        val updatedAt = r.instant("updatedAt", required = true)

        r.firstError?.let { return null to it }
        return Values(
            projectId = projectId!!, title = title!!, content = content, latitude = latitude, longitude = longitude,
            altitude = altitude, recordedAt = recordedAt!!, deletedAt = deletedAt, createdAt = createdAt!!,
            updatedAt = updatedAt!!,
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
            INSERT INTO notes (
                id, user_id, project_id, title, content, latitude, longitude, altitude, recorded_at,
                deleted_at, created_at, updated_at, version, change_seq, last_op_id
            ) VALUES (
                :id, :userId, :projectId, :title, :content, :latitude, :longitude, :altitude, :recordedAt,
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
            UPDATE notes SET
                project_id = :projectId, title = :title, content = :content, latitude = :latitude,
                longitude = :longitude, altitude = :altitude, recorded_at = :recordedAt, deleted_at = :deletedAt,
                created_at = :createdAt, updated_at = :updatedAt,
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
        check(rows == 1) { "Note $entityId of user $userId was not updated" }
    }

    override fun load(entityId: UUID): StoredRecord? =
        jdbc.sql("SELECT $COLUMNS FROM notes WHERE id = :id")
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
            SELECT $COLUMNS FROM notes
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
        "content" to v.content,
        "latitude" to v.latitude.toDecimal(),
        "longitude" to v.longitude.toDecimal(),
        "altitude" to v.altitude.toDecimal(),
        "recordedAt" to v.recordedAt.toDb(),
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
                "content" to rs.getString("content"),
                "latitude" to rs.doubleOrNull("latitude"),
                "longitude" to rs.doubleOrNull("longitude"),
                "altitude" to rs.doubleOrNull("altitude"),
                "recordedAt" to rs.instant("recorded_at").toString(),
                "deletedAt" to deletedAt?.toString(),
                "createdAt" to rs.instant("created_at").toString(),
                "updatedAt" to rs.instant("updated_at").toString(),
            ),
        )
    }

    private companion object {
        const val COLUMNS =
            "id, user_id, project_id, title, content, latitude, longitude, altitude, recorded_at, deleted_at, " +
                    "created_at, updated_at, version, change_seq, last_op_id"
    }
}