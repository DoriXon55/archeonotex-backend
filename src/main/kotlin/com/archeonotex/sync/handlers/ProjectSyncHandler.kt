package com.archeonotex.projects

import com.archeonotex.sync.dto.SyncRecord
import com.archeonotex.sync.handlers.ChangedRecord
import com.archeonotex.sync.handlers.PayloadReader
import com.archeonotex.sync.handlers.StoredRecord
import com.archeonotex.sync.handlers.SyncEntityHandler
import com.archeonotex.sync.handlers.WriteMeta
import com.archeonotex.sync.handlers.doubleOrNull
import com.archeonotex.sync.handlers.instant
import com.archeonotex.sync.handlers.instantOrNull
import com.archeonotex.sync.handlers.localDateOrNull
import com.archeonotex.sync.handlers.toDb
import com.archeonotex.sync.handlers.toDbOrNull
import com.archeonotex.sync.handlers.toDecimal
import com.archeonotex.sync.handlers.uuid
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import java.sql.ResultSet
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Sync handler for the "projects" table (entityType "project").
 */
@Component
class ProjectSyncHandler(private val jdbc: JdbcClient) : SyncEntityHandler {

    override val entityType = "project"

    private data class Values(
        val name: String,
        val description: String?,
        val azpNumber: String?,
        val permitNumber: String?,
        val permitIssuedAt: LocalDate?,
        val permitExpiresAt: LocalDate?,
        val reportDeadlineAt: LocalDate?,
        val latitude: Double?,
        val longitude: Double?,
        val locationName: String?,
        val isArchived: Boolean,
        val deletedAt: Instant?,
        val createdAt: Instant,
        val updatedAt: Instant,
    )

    private fun read(record: Map<String, Any?>): Pair<Values?, String?> {
        val r = PayloadReader(record)
        val name = r.text("name", required = true, maxLength = 255)
        val description = r.text("description", maxLength = 5000)
        val azpNumber = r.text("azpNumber", maxLength = 50)
        val permitNumber = r.text("permitNumber", maxLength = 100)
        val permitIssuedAt = r.date("permitIssuedAt")
        val permitExpiresAt = r.date("permitExpiresAt")
        val reportDeadlineAt = r.date("reportDeadlineAt")
        val latitude = r.number("latitude", min = -90.0, max = 90.0)
        val longitude = r.number("longitude", min = -180.0, max = 180.0)
        val locationName = r.text("locationName", maxLength = 255)
        val isArchived = r.bool("isArchived", required = true)
        val deletedAt = r.instant("deletedAt")
        val createdAt = r.instant("createdAt", required = true)
        val updatedAt = r.instant("updatedAt", required = true)

        r.firstError?.let { return null to it }
        return Values(
            name = name!!, description = description, azpNumber = azpNumber, permitNumber = permitNumber,
            permitIssuedAt = permitIssuedAt, permitExpiresAt = permitExpiresAt, reportDeadlineAt = reportDeadlineAt,
            latitude = latitude, longitude = longitude, locationName = locationName, isArchived = isArchived!!,
            deletedAt = deletedAt, createdAt = createdAt!!, updatedAt = updatedAt!!,
        ) to null
    }

    override fun validate(userId: UUID, record: Map<String, Any?>): String? = read(record).second

    override fun insert(userId: UUID, entityId: UUID, record: Map<String, Any?>, meta: WriteMeta) {
        val values = requireNotNull(read(record).first) { "validate() must pass before insert()" }
        jdbc.sql(
            """
            INSERT INTO projects (
                id, user_id, name, description, azp_number, permit_number, permit_issued_at, permit_expires_at,
                report_deadline_at, latitude, longitude, location_name, is_archived, deleted_at, created_at, updated_at,
                version, change_seq, last_op_id
            ) VALUES (
                :id, :userId, :name, :description, :azpNumber, :permitNumber, :permitIssuedAt, :permitExpiresAt,
                :reportDeadlineAt, :latitude, :longitude, :locationName, :isArchived, :deletedAt, :createdAt, :updatedAt,
                :version, :changeSeq, :opId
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
            UPDATE projects SET
                name = :name, description = :description, azp_number = :azpNumber, permit_number = :permitNumber,
                permit_issued_at = :permitIssuedAt, permit_expires_at = :permitExpiresAt,
                report_deadline_at = :reportDeadlineAt, latitude = :latitude, longitude = :longitude,
                location_name = :locationName, is_archived = :isArchived, deleted_at = :deletedAt,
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
        check(rows == 1) { "Project $entityId of user $userId was not updated" }
    }

    override fun load(entityId: UUID): StoredRecord? =
        jdbc.sql("SELECT $COLUMNS FROM projects WHERE id = :id")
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
            SELECT $COLUMNS FROM projects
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
        "name" to v.name,
        "description" to v.description,
        "azpNumber" to v.azpNumber,
        "permitNumber" to v.permitNumber,
        "permitIssuedAt" to v.permitIssuedAt,
        "permitExpiresAt" to v.permitExpiresAt,
        "reportDeadlineAt" to v.reportDeadlineAt,
        "latitude" to v.latitude.toDecimal(),
        "longitude" to v.longitude.toDecimal(),
        "locationName" to v.locationName,
        "isArchived" to v.isArchived,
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
                "name" to rs.getString("name"),
                "description" to rs.getString("description"),
                "azpNumber" to rs.getString("azp_number"),
                "permitNumber" to rs.getString("permit_number"),
                "permitIssuedAt" to rs.localDateOrNull("permit_issued_at")?.toString(),
                "permitExpiresAt" to rs.localDateOrNull("permit_expires_at")?.toString(),
                "reportDeadlineAt" to rs.localDateOrNull("report_deadline_at")?.toString(),
                "latitude" to rs.doubleOrNull("latitude"),
                "longitude" to rs.doubleOrNull("longitude"),
                "locationName" to rs.getString("location_name"),
                "isArchived" to rs.getBoolean("is_archived"),
                "deletedAt" to deletedAt?.toString(),
                "createdAt" to rs.instant("created_at").toString(),
                "updatedAt" to rs.instant("updated_at").toString(),
            ),
        )
    }

    private companion object {
        const val COLUMNS =
            "id, user_id, name, description, azp_number, permit_number, permit_issued_at, permit_expires_at, " +
                    "report_deadline_at, latitude, longitude, location_name, is_archived, deleted_at, created_at, " +
                    "updated_at, version, change_seq, last_op_id"
    }
}