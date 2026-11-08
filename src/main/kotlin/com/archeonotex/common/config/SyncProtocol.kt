package com.archeonotex.common.config



object SyncProtocol {
    const val CURRENT = 1
    val SUPPORTED: Set<Int> = setOf(CURRENT)

    const val MAX_PUSH_OPERATIONS = 500
}


class UnsupportedProtocolException(val protocol: Int) : RuntimeException("Unsupported protocol: $protocol")
class InvalidCursorException(val cursor: String) : RuntimeException("Invalid cursor: $cursor")
class TooManyOperationsException(val count: Int) : RuntimeException("Too many operations in one push: $count")

fun requireSupportedProtocol(protocol: Int) {
    if (protocol !in SyncProtocol.SUPPORTED) throw UnsupportedProtocolException(protocol)
}

fun requireOperationLimit(count: Int) {
    if (count > SyncProtocol.MAX_PUSH_OPERATIONS) throw TooManyOperationsException(count)
}