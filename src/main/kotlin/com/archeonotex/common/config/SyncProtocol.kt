package com.archeonotex.common.config



object SyncProtocol {
    const val CURRENT = 1
    val SUPPORTED: Set<Int> = setOf(CURRENT)
}


class UnsupportedProtocolException(val protocol: Int) : RuntimeException("Unsupported protocol: $protocol")
class InvalidCursorException(val cursor: String) : RuntimeException("Invalid cursor: $cursor")

fun requireSupportedProtocol(protocol: Int) {
    if (protocol !in SyncProtocol.SUPPORTED) throw UnsupportedProtocolException(protocol)
}