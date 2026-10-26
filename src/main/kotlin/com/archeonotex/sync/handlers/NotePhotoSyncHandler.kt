package com.archeonotex.notes

import com.archeonotex.sync.dto.SyncRecord
import com.archeonotex.sync.handlers.ChangedRecord
import com.archeonotex.sync.handlers.PayloadReader
import com.archeonotex.sync.handlers.StoredRecord
import com.archeonotex.sync.handlers.SyncEntityHandler
import com.archeonotex.sync.handlers.WriteMeta
import com.archeonotex.sync.handlers.instant
import com.archeonotex.sync.handlers.instantOrNull
import com.archeonotex.sync.handlers.toDb
import com.archeonotex.sync.handlers.toDbOrNull
import com.archeonotex.sync.handlers.uuid
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID

/**
 * Sync handler for the "note_photos" table (entityType "note_photo").
 */
@Component
class NotePhotoSyncHandler(private val jdbc: JdbcClient) : SyncEntityHandler {

    override val entityType = "note_photo"

    private data class Values(
        val noteId: UUID,
        val driveFileId: String,
        val fileName: String,
        val fileSize: Long,
        val mimeType: String,
        val sortOrder: Long,
        val deletedAt: Instant?,
        val createdAt: Instant,
        val updatedAt: Instant,
    )

    private fun read(record: Map<String, Any?>): Pair<Values?, String?> {
        val r = PayloadReader(record)
        val noteId = r.uuid("noteId", required = true)
        val driveFileId = r.text("driveFileId", required = true, maxLength = 255)
        val fileName = r.text("fileName", required = true, maxLength = 255)
        val fileSize = r.integer("fileSize", min = 0, max = Long.MAX_VALUE, required = true)
        val mimeType = r.text("mimeType", required = true, maxLength = 100)
        val sortOrder = r.integer("sortOrder", min = 0, max = Int.MAX_VALUE.toLong(), required = true)
        val deletedAt = r.instant("deletedAt")
        val createdAt = r.instant("createdAt", required = true)
        val updatedAt = r.instant("updatedAt", required = true)

        r.firstError?.let { return null to it }
        return Values(
            noteId = noteId!!, driveFileId = driveFileId!!, fileName = fileName!!, fileSize = fileSize!!,
            mimeType = mimeType!!, sortOrder = sortOrder!!, deletedAt = deletedAt, createdAt = createdAt!!,
            updatedAt = updatedAt!!,
        ) to null
    }

    override fun validate(userId: UUID, record: Map<String, Any?>): String? {
        val (values, error) = read(record)
        if (error != null) return error
        values!!

        val parentDeleted: Boolean = jdbc.sql(
            "SELECT deleted_at IS NOT NULL AS deleted FROM notes WHERE id = :noteId AND user_id = :userId",
        )
            .param("noteId", values.noteId)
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
            INSERT INTO note_photos (
                id, user_id, note_id, drive_file_id, file_name, file_size, mime_type, sort_order,
                deleted_at, created_at, updated_at, version, change_seq, last_op_id
            ) VALUES (
                :id, :userId, :noteId, :driveFileId, :fileName, :fileSize, :mimeType, :sortOrder,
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
            UPDATE note_photos SET
                note_id = :noteId, drive_file_id = :driveFileId, file_name = :fileName,
                file_size = :fileSize, mime_type = :mimeType, sort_order = :sortOrder, deleted_at = :deletedAt,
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
        check(rows == 1) { "Note photo $entityId of user $userId was not updated" }
    }

    override fun load(entityId: UUID): StoredRecord? =
        jdbc.sql("SELECT $COLUMNS FROM note_photos WHERE id = :id")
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
            SELECT $COLUMNS FROM note_photos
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
        "noteId" to v.noteId,
        "driveFileId" to v.driveFileId,
        "fileName" to v.fileName,
        "fileSize" to v.fileSize,
        "mimeType" to v.mimeType,
        "sortOrder" to v.sortOrder.toInt(),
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
                "noteId" to rs.uuid("note_id").toString(),
                "driveFileId" to rs.getString("drive_file_id"),
                "fileName" to rs.getString("file_name"),
                "fileSize" to rs.getLong("file_size"),
                "mimeType" to rs.getString("mime_type"),
                "sortOrder" to rs.getInt("sort_order"),
                "deletedAt" to deletedAt?.toString(),
                "createdAt" to rs.instant("created_at").toString(),
                "updatedAt" to rs.instant("updated_at").toString(),
            ),
        )
    }

    private companion object {
        const val COLUMNS =
            "id, user_id, note_id, drive_file_id, file_name, file_size, mime_type, sort_order, deleted_at, " +
                    "created_at, updated_at, version, change_seq, last_op_id"
    }
}