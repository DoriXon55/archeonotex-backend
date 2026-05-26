package com.archeonotex.ai.dto

data class AiUsageStats(
    val usesRemaining: Int,
    val usesTotal: Int,
    val resetsAt: String
)
