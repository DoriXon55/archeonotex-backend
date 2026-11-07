package com.archeonotex.sync.service

import com.archeonotex.common.config.InvalidCursorException
import com.archeonotex.common.enums.OperationType
import com.archeonotex.common.enums.PushStatus
import com.archeonotex.common.enums.VersionCheck
import com.archeonotex.sync.dto.*
import com.archeonotex.sync.handlers.StoredRecord
import com.archeonotex.sync.handlers.SyncEntityHandler
import com.archeonotex.sync.handlers.WriteMeta
import com.archeonotex.sync.handlers.longOrNull
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Isolation
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class SyncServiceImpl(
    handlers: List<SyncEntityHandler>,
    private val jdbc: JdbcClient,
) : SyncService {

    private val handlers = handlers.associateBy { it.entityType }


    @Transactional
    override fun push(
        request: PushRequest,
        userId: UUID
    ): PushResponse {
        val counter = ChangeCounter(lockCounter(userId))

        val results = request.operations.map { op ->
            handle(
                userId, request.deviceId,
                op, counter
            )
        }
        saveCounter(userId, counter.last)
        return PushResponse(results)

    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    override fun pull(
        request: PullRequest,
        userId: UUID
    ): PullResponse {
        val after = parseCursor(request.cursor)
        val limit = request.limit.coerceIn(1, MAX_PULL_LIMIT)

        val lastSeq = jdbc.sql("SELECT last_change_seq FROM sync_state WHERE user_id = :userId")
            .param("userId", userId)
            .query { rs, _ -> rs.getLong("last_change_seq") }
            .optional()
            .orElse(0L)

        if (request.cursor != null && after > lastSeq) {
            return PullResponse(changes = emptyList(), nextCursor = "0", hasMore = false, resyncRequired = true)
        }


        val merged = handlers.values
            .flatMap { it.changesSince(userId, after, limit + 1) }
            .sortedBy { it.changeSeq }
            .take(limit + 1)

        val page = merged.take(limit)
        return PullResponse(
            changes = page.map { it.record },
            nextCursor = (page.lastOrNull()?.changeSeq ?: after).toString(),
            hasMore = merged.size > limit
        )
    }


    private fun parseCursor(cursor: String?): Long {
        if (cursor == null) return 0
        val value = cursor.toLongOrNull()
        if (value == null || value < 0) throw InvalidCursorException(cursor)
        return value
    }

    private fun handle(userId: UUID, deviceId: UUID, op: PushOperation, counter: ChangeCounter): PushResult {
        val handler = handlers[op.entityType] ?: return rejected(op, "UNKNOWN_ENTITY")

        findStoredResult(userId, op, handler)?.let { return it }

        val stored = handler.load(op.entityId)
        if (stored != null && stored.ownerId != userId) return rejected(op, "NOT_OWNER")

        if (stored == null) {
            if (op.baseVersion != 0L) return rejected(op, "NOT_FOUND")
        } else {
            val sameDevice = writtenBy(userId, stored.lastOpId) == deviceId
            when (checkVersion(op.baseVersion, stored.record.version, sameDevice)) {
                VersionCheck.OK -> Unit
                VersionCheck.BAD_BASE -> return rejected(op, "BAD_BASE_VERSION")
                VersionCheck.CONFLICT -> return conflict(op, stored.record)
            }
            if (stored.record.deleted && op.operation != OperationType.DELETE) return conflict(op, stored.record)
        }

        val record = mergePayload(stored, op)
        handler.validate(userId, record)?.let { reason -> return rejected(op, reason) }

        val meta = WriteMeta(version = (stored?.record?.version ?: 0L) + 1, changeSeq = counter.next(), opId = op.opId)
        if (stored == null) handler.insert(userId, op.entityId, record, meta)
        else handler.update(userId, op.entityId, record, meta)

        saveApplied(userId, deviceId, op, meta.version)

        return PushResult(
            opId = op.opId,
            status = PushStatus.APPLIED,
            version = meta.version
        )

    }




    private fun lockCounter(userId: UUID): Long {
        jdbc.sql("INSERT INTO sync_state (user_id) VALUES (:userId) ON CONFLICT (user_id) DO NOTHING")
            .param("userId", userId)
            .update()
        return jdbc.sql("SELECT last_change_seq FROM sync_state WHERE user_id = :userId FOR UPDATE")
            .param("userId", userId)
            .query { rs, _ -> rs.getLong("last_change_seq") }
            .single()
    }

    private fun saveCounter(userId: UUID, last: Long) {
        jdbc.sql("UPDATE sync_state SET last_change_seq = :last WHERE user_id = :userId")
            .param("last", last)
            .param("userId", userId)
            .update()
    }

    private class StoredOp(val status: String, val version: Long?, val reason: String?)

    private fun findStoredResult(userId: UUID, op: PushOperation, handler: SyncEntityHandler): PushResult? {
        val saved = jdbc.sql("SELECT status, version, reason FROM sync_ops WHERE user_id = :userId AND op_id = :opId")
            .param("userId", userId)
            .param("opId", op.opId)
            .query { rs, _ -> StoredOp(rs.getString("status"), rs.longOrNull("version"), rs.getString("reason")) }
            .optional()
            .orElse(null) ?: return null

        if (saved.status == "REJECTED") return rejected(op, saved.reason ?: "REJECTED")

        val version = saved.version!!
        val current = handler.load(op.entityId)?.record
        return PushResult(
            opId = op.opId,
            status = PushStatus.APPLIED,
            version = version,
            serverRecord = current?.takeIf { it.version > version },
        )
    }

    private fun writtenBy(userId: UUID, opId: UUID?): UUID? {
        if (opId == null) return null
        return jdbc.sql("SELECT device_id FROM sync_ops WHERE user_id = :userId AND op_id = :opId")
            .param("userId", userId)
            .param("opId", opId)
            .query { rs, _ -> rs.getObject("device_id", UUID::class.java) }
            .optional()
            .orElse(null)
    }


    private fun saveApplied(userId: UUID, deviceId: UUID, op: PushOperation, version: Long) {
        jdbc.sql(
            """
        INSERT INTO sync_ops (op_id, user_id, device_id, entity_type, entity_id, status, version)
        VALUES (:opId, :userId, :deviceId, :entityType, :entityId, 'APPLIED', :version)
        """.trimIndent(),
        )
            .param("opId", op.opId)
            .param("userId", userId)
            .param("deviceId", deviceId)
            .param("entityType", op.entityType)
            .param("entityId", op.entityId)
            .param("version", version)
            .update()
    }

    private fun mergePayload(storedRecord: StoredRecord?, op: PushOperation): Map<String, Any?> {
        return (storedRecord?.record?.payload ?: emptyMap()) + op.payload
    }

    private fun rejected(op: PushOperation, reason: String): PushResult =
        PushResult(opId = op.opId, status = PushStatus.REJECTED, reason = reason)

    private fun conflict(op: PushOperation, server: SyncRecord): PushResult =
        PushResult(opId = op.opId, status = PushStatus.CONFLICT, reason = "VERSION_CONFLICT", serverRecord = server)

    init {
        require(this.handlers.size == handlers.size) { "Two sync handlers with the same entityType" }
    }

    companion object {
        const val MAX_PULL_LIMIT = 500
    }

}


internal fun checkVersion(base: Long, current: Long, writtenBySameDevice: Boolean): VersionCheck = when {
    base == current -> VersionCheck.OK
    writtenBySameDevice && base == current - 1 -> VersionCheck.OK
    base > current -> VersionCheck.BAD_BASE
    else -> VersionCheck.CONFLICT
}

private class ChangeCounter(var last: Long) {
    fun next(): Long = ++last
}