package com.archeonotex.sync.handlers

import com.archeonotex.sync.dto.SyncRecord
import java.util.UUID

/**
 * Everything the sync engine needs to know about ONE table.
 *
 * The engine (SyncService) is the same for every table: it keeps the order of operations, checks sync_ops,
 * compares versions, takes the next change number and builds the results. It never writes SQL for a
 * specific table - it asks the handler registered for the operation's entityType.
 *
 * Spring collects every @Component implementing this interface; the engine can take them as
 * `handlers: List<SyncEntityHandler>` and build a map with `handlers.associateBy { it.entityType }`.
 */
interface SyncEntityHandler {

    /** Value of PushOperation.entityType / SyncRecord.entityType, e.g. "artifact". */
    val entityType: String

    /**
     * Current server state of a record, looked up by ID only (not by user):
     * the engine must notice when the ID belongs to someone else and reject the operation,
     * instead of trying to INSERT a second row with the same primary key.
     *
     * @return null when there is no such row at all
     */
    fun load(entityId: UUID): StoredRecord?

    /**
     * Checks a complete record (for UPDATE: the stored payload with the pushed keys laid over it)
     * against every rule the database would enforce, plus ownership of the parent.
     *
     * @return null when the record can be written, otherwise a short reason for REJECTED
     */
    fun validate(userId: UUID, record: Map<String, Any?>): String?

    /** Writes a new row. Called only after [validate] returned null. */
    fun insert(userId: UUID, entityId: UUID, record: Map<String, Any?>, meta: WriteMeta)

    /** Overwrites an existing row of this user (a tombstone is an update with deletedAt set). */
    fun update(userId: UUID, entityId: UUID, record: Map<String, Any?>, meta: WriteMeta)

    /** Rows of this user changed after [afterSeq], ordered by change_seq, at most [limit] rows (tombstones included). */
    fun changesSince(userId: UUID, afterSeq: Long, limit: Int): List<ChangedRecord>
}

/** A row as stored on the server, with its owner. */
data class StoredRecord(
    val ownerId: UUID,
    /**
     * Operation that wrote the current version (column last_op_id). The engine looks it up in sync_ops to apply
     * the successor rule: same device_id and baseVersion = version - 1 means "next edit after a lost answer", not a conflict.
     */
    val lastOpId: UUID?,
    val record: SyncRecord,
)

/** Values assigned by the engine for one write. */
data class WriteMeta(
    val version: Long,
    val changeSeq: Long,
    val opId: UUID,
)

/** A row returned for pull; [changeSeq] lets the engine merge rows from all tables in one order. */
data class ChangedRecord(
    val changeSeq: Long,
    val record: SyncRecord,
)