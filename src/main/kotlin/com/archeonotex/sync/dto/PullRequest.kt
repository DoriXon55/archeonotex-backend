package com.archeonotex.sync.dto

data class PullRequest(val protocol: Int, val cursor: String?, val limit: Int)