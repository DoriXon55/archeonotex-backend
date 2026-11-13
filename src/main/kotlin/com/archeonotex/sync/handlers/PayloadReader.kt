package com.archeonotex.sync.handlers

import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.UUID

/**
 * Reads typed values from a payload and collects validation errors, so every handler checks fields the same way.
 *
 * Every getter returns the value or null. A wrong value (missing required field, wrong type, too long,
 * out of range) is recorded, and [firstError] (e.g. "TOO_LONG:name") becomes the REJECTED reason.
 *
 */
class PayloadReader(private val payload: Map<String, Any?>) {

    private val errors = mutableListOf<String>()

    val firstError: String? get() = errors.firstOrNull()

    fun text(key: String, required: Boolean = false, maxLength: Int = Int.MAX_VALUE): String? {
        val value = payload[key] ?: return missing(key, required)
        if (value !is String) return fail("NOT_TEXT:$key")
        if (required && value.isBlank()) return fail("BLANK:$key")
        if (value.length > maxLength) return fail("TOO_LONG:$key")
        return value
    }

    fun uuid(key: String, required: Boolean = false): UUID? {
        val text = text(key, required) ?: return null
        return try {
            UUID.fromString(text)
        } catch (e: IllegalArgumentException) {
            fail("NOT_UUID:$key")
        }
    }

    fun number(key: String, min: Double, max: Double, required: Boolean = false): Double? {
        val value = payload[key] ?: return missing(key, required)
        if (value !is Number) return fail("NOT_NUMBER:$key")
        val number = value.toDouble()
        if (number.isNaN() || number < min || number > max) return fail("OUT_OF_RANGE:$key")
        return number
    }

    fun integer(key: String, min: Long, max: Long, required: Boolean = false): Long? {
        val value = payload[key] ?: return missing(key, required)
        if (value !is Int && value !is Long) return fail("NOT_INTEGER:$key")
        val number = (value as Number).toLong()
        if (number < min || number > max) return fail("OUT_OF_RANGE:$key")
        return number
    }

    fun bool(key: String, required: Boolean = false): Boolean? {
        val value = payload[key] ?: return missing(key, required)
        return value as? Boolean ?: fail("NOT_BOOLEAN:$key")
    }

    fun instant(key: String, required: Boolean = false): Instant? {
        val text = text(key, required) ?: return null
        return try {
            Instant.parse(text)
        } catch (e: DateTimeParseException) {
            fail("NOT_INSTANT:$key")
        }
    }

    fun date(key: String, required: Boolean = false): LocalDate? {
        val text = text(key, required) ?: return null
        return try {
            LocalDate.parse(text)
        } catch (e: DateTimeParseException) {
            fail("NOT_DATE:$key")
        }
    }

    private fun <T> missing(key: String, required: Boolean): T? {
        if (required) errors += "MISSING:$key"
        return null
    }

    private fun <T> fail(error: String): T? {
        errors += error
        return null
    }
}