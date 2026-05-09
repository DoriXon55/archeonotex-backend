package com.archeonotex.project.dto

import com.archeonotex.common.enums.SyncStatus
import java.math.BigDecimal
import java.time.LocalDate

data class UpdateProjectInput (
    val name: String?,
    val description: String?,
    val azpNumber: String?,
    val permitNumber: String?,
    val permitIssuedAt: LocalDate?,
    val permitExpiresAt: LocalDate?,
    val latitude: BigDecimal?,
    val longitude: BigDecimal?,
    val locationName: String?,
    val syncStatus: SyncStatus?
)