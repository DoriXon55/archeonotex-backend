package com.archeonotex.sync.handlers

import java.math.BigDecimal
import java.sql.ResultSet
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID

// Conversions between Kotlin types and JDBC, shared by all sync handlers.
// The PostgreSQL driver maps TIMESTAMPTZ to OffsetDateTime (not Instant), DATE to LocalDate,
// UUID to UUID and DECIMAL to BigDecimal.

/** Value for a TIMESTAMPTZ parameter. */
fun Instant.toDb(): OffsetDateTime = atOffset(ZoneOffset.UTC)

fun Instant?.toDbOrNull(): OffsetDateTime? = this?.toDb()

/** Value for a DECIMAL parameter (Double -> exact decimal text, e.g. 12.5 -> 12.5, not 12.4999...). */
fun Double?.toDecimal(): BigDecimal? = this?.let(BigDecimal::valueOf)

fun ResultSet.instant(column: String): Instant = getObject(column, OffsetDateTime::class.java).toInstant()

fun ResultSet.instantOrNull(column: String): Instant? = getObject(column, OffsetDateTime::class.java)?.toInstant()

fun ResultSet.localDateOrNull(column: String): LocalDate? = getObject(column, LocalDate::class.java)

fun ResultSet.uuid(column: String): UUID = getObject(column, UUID::class.java)

fun ResultSet.doubleOrNull(column: String): Double? = getBigDecimal(column)?.toDouble()

/** getLong/getInt return 0 for SQL NULL, so nullable integer columns need getObject. */
fun ResultSet.longOrNull(column: String): Long? = getObject(column)?.let { (it as Number).toLong() }