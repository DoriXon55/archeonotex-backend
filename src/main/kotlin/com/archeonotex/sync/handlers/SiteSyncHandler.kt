package com.archeonotex.sync.handlers

import com.archeonotex.sync.dto.SyncRecord
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID

/**
 * Sync handler for the "sites" table (entityType "site").
 *
 * A site belongs to a project; notes and artifacts belong to a site.
 */
@Component
class SiteSyncHandler(private val jdbc: JdbcClient) : SyncEntityHandler {

    override val entityType = "site"

    private data class Values(
        val projectId: UUID,
        val locality: String,
        val name: String?,
        val localityNumber: String?,
        val azpArea: String?,
        val azpNumber: String?,
        val description: String?,
        val latitude: Double?,
        val longitude: Double?,
        val deletedAt: Instant?,
        val createdAt: Instant,
        val updatedAt: Instant,
    )

    private fun read(record: Map<String, Any?>): Pair<Values?, String?> {
        val r = PayloadReader(record)
        val projectId = r.uuid("projectId", required = true)
        val locality = r.text("locality", required = true, maxLength = 255)
        val name = r.text("name", maxLength = 255)
        val localityNumber = r.text("localityNumber", maxLength = 20)
        val azpArea = r.text("azpArea", maxLength = 20)
        val azpNumber = r.text("azpNumber", maxLength = 20)
        val description = r.text("description", maxLength = 5000)
        val latitude = r.number("latitude", min = -90.0, max = 90.0)
        val longitude = r.number("longitude", min = -180.0, max = 180.0)
        val deletedAt = r.instant("deletedAt")
        val createdAt = r.instant("createdAt", required = true)
        val updatedAt = r.instant("updatedAt", required = true)

        r.firstError?.let { return null to it }
        return Values(
            projectId = projectId!!, locality = locality!!, name = name, localityNumber = localityNumber,
            azpArea = azpArea, azpNumber = azpNumber, description = description, latitude = latitude,
            longitude = longitude, deletedAt = deletedAt, createdAt = createdAt!!, updatedAt = updatedAt!!,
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
            INSERT INTO sites (
                id, user_id, project_id, locality, name, locality_number, azp_area, azp_number, description,
                latitude, longitude, deleted_at, created_at, updated_at, version, change_seq, last_op_id
            ) VALUES (
                :id, :userId, :projectId, :locality, :name, :localityNumber, :azpArea, :azpNumber, :description,
                :latitude, :longitude, :deletedAt, :createdAt, :updatedAt, :version, :changeSeq, :opId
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
            UPDATE sites SET
                project_id = :projectId, locality = :locality, name = :name, locality_number = :localityNumber,
                azp_area = :azpArea, azp_number = :azpNumber, description = :description,
                latitude = :latitude, longitude = :longitude, deleted_at = :deletedAt,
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
        check(rows == 1) { "Site $entityId of user $userId was not updated" }
    }

    override fun load(entityId: UUID): StoredRecord? =
        jdbc.sql("SELECT $COLUMNS FROM sites WHERE id = :id")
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
            SELECT $COLUMNS FROM sites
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
        "locality" to v.locality,
        "name" to v.name,
        "localityNumber" to v.localityNumber,
        "azpArea" to v.azpArea,
        "azpNumber" to v.azpNumber,
        "description" to v.description,
        "latitude" to v.latitude.toDecimal(),
        "longitude" to v.longitude.toDecimal(),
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
                "locality" to rs.getString("locality"),
                "name" to rs.getString("name"),
                "localityNumber" to rs.getString("locality_number"),
                "azpArea" to rs.getString("azp_area"),
                "azpNumber" to rs.getString("azp_number"),
                "description" to rs.getString("description"),
                "latitude" to rs.doubleOrNull("latitude"),
                "longitude" to rs.doubleOrNull("longitude"),
                "deletedAt" to deletedAt?.toString(),
                "createdAt" to rs.instant("created_at").toString(),
                "updatedAt" to rs.instant("updated_at").toString(),
            ),
        )
    }

    private companion object {
        const val COLUMNS =
            "id, user_id, project_id, locality, name, locality_number, azp_area, azp_number, description, " +
                    "latitude, longitude, deleted_at, created_at, updated_at, version, change_seq, last_op_id"
    }
}