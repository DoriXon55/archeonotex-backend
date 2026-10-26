package com.archeonotex.sync.handlers

import com.archeonotex.sync.dto.SyncRecord
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import java.sql.ResultSet
import java.time.Instant
import java.util.UUID

/**
 * Sync handler for the "artifacts" table (entityType "artifact").
 *
 * Payload keys are the same as in the mobile app (ArtifactSyncAdapter in EntitySyncAdapters.kt):
 * projectId, artifactNumber, name, material, dimensions, weight, conditionState, context, depth,
 * latitude, longitude, recordedAt, deletedAt, createdAt, updatedAt.
 */
@Component
class ArtifactSyncHandler(private val jdbc: JdbcClient) : SyncEntityHandler {

    override val entityType = "artifact"

    /** A record after validation, with proper Kotlin types. Used by validate() and by the writes. */
    private data class Values(
        val projectId: UUID,
        val artifactNumber: String,
        val name: String,
        val material: String?,
        val dimensions: String?,
        val weight: Double?,
        val conditionState: String?,
        val context: String?,
        val depth: Double?,
        val latitude: Double?,
        val longitude: Double?,
        val recordedAt: Instant,
        val deletedAt: Instant?,
        val createdAt: Instant,
        val updatedAt: Instant,
    )

    /**
     * Reads and checks every field. Returns the values, or null and the reason.
     */
    private fun read(record: Map<String, Any?>): Pair<Values?, String?> {
        val r = PayloadReader(record)
        val projectId = r.uuid("projectId", required = true)
        val artifactNumber = r.text("artifactNumber", required = true, maxLength = 50)
        val name = r.text("name", required = true, maxLength = 255)
        val material = r.text("material", maxLength = 100)
        val dimensions = r.text("dimensions", maxLength = 100)
        val weight = r.number("weight", min = 0.0, max = 999_999.99)
        val conditionState = r.text("conditionState", maxLength = 1000)
        val context = r.text("context", maxLength = 2000)
        val depth = r.number("depth", min = -9_999.99, max = 9_999.99)
        val latitude = r.number("latitude", min = -90.0, max = 90.0)
        val longitude = r.number("longitude", min = -180.0, max = 180.0)
        val recordedAt = r.instant("recordedAt", required = true)
        val deletedAt = r.instant("deletedAt")
        val createdAt = r.instant("createdAt", required = true)
        val updatedAt = r.instant("updatedAt", required = true)

        r.firstError?.let { return null to it }
        return Values(
            projectId = projectId!!, artifactNumber = artifactNumber!!, name = name!!,
            material = material, dimensions = dimensions, weight = weight, conditionState = conditionState,
            context = context, depth = depth, latitude = latitude, longitude = longitude,
            recordedAt = recordedAt!!, deletedAt = deletedAt, createdAt = createdAt!!, updatedAt = updatedAt!!,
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
            INSERT INTO artifacts (
                id, user_id, project_id, artifact_number, name, material, dimensions, weight, condition_state,
                context, depth, latitude, longitude, recorded_at, deleted_at, created_at, updated_at,
                version, change_seq, last_op_id
            ) VALUES (
                :id, :userId, :projectId, :artifactNumber, :name, :material, :dimensions, :weight, :conditionState,
                :context, :depth, :latitude, :longitude, :recordedAt, :deletedAt, :createdAt, :updatedAt,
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
            UPDATE artifacts SET
                project_id = :projectId, artifact_number = :artifactNumber, name = :name, material = :material,
                dimensions = :dimensions, weight = :weight, condition_state = :conditionState, context = :context,
                depth = :depth, latitude = :latitude, longitude = :longitude, recorded_at = :recordedAt,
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
        check(rows == 1) { "Artifact $entityId of user $userId was not updated" }
    }

    override fun load(entityId: UUID): StoredRecord? =
        jdbc.sql("SELECT $COLUMNS FROM artifacts WHERE id = :id")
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
            SELECT $COLUMNS FROM artifacts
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

    /** Values -> SQL parameters (names as in the SQL above). Dates as OffsetDateTime, decimals as BigDecimal. */
    private fun toParams(v: Values): Map<String, Any?> = mapOf(
        "projectId" to v.projectId,
        "artifactNumber" to v.artifactNumber,
        "name" to v.name,
        "material" to v.material,
        "dimensions" to v.dimensions,
        "weight" to v.weight.toDecimal(),
        "conditionState" to v.conditionState,
        "context" to v.context,
        "depth" to v.depth.toDecimal(),
        "latitude" to v.latitude.toDecimal(),
        "longitude" to v.longitude.toDecimal(),
        "recordedAt" to v.recordedAt.toDb(),
        "deletedAt" to v.deletedAt.toDbOrNull(),
        "createdAt" to v.createdAt.toDb(),
        "updatedAt" to v.updatedAt.toDb(),
    )

    /** SQL row  envelope with the same payload keys the app sends. Dates go out as ISO strings. */
    private fun toSyncRecord(rs: ResultSet): SyncRecord {
        val deletedAt = rs.instantOrNull("deleted_at")
        return SyncRecord(
            entityType = entityType,
            entityId = rs.uuid("id"),
            version = rs.getLong("version"),
            deleted = deletedAt != null,
            payload = mapOf(
                "projectId" to rs.uuid("project_id").toString(),
                "artifactNumber" to rs.getString("artifact_number"),
                "name" to rs.getString("name"),
                "material" to rs.getString("material"),
                "dimensions" to rs.getString("dimensions"),
                "weight" to rs.doubleOrNull("weight"),
                "conditionState" to rs.getString("condition_state"),
                "context" to rs.getString("context"),
                "depth" to rs.doubleOrNull("depth"),
                "latitude" to rs.doubleOrNull("latitude"),
                "longitude" to rs.doubleOrNull("longitude"),
                "recordedAt" to rs.instant("recorded_at").toString(),
                "deletedAt" to deletedAt?.toString(),
                "createdAt" to rs.instant("created_at").toString(),
                "updatedAt" to rs.instant("updated_at").toString(),
            ),
        )
    }

    private companion object {
        const val COLUMNS =
            "id, user_id, project_id, artifact_number, name, material, dimensions, weight, condition_state, " +
                    "context, depth, latitude, longitude, recorded_at, deleted_at, created_at, updated_at, " +
                    "version, change_seq, last_op_id"
    }
}