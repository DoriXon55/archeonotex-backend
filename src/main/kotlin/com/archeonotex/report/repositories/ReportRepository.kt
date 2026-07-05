package com.archeonotex.report.repositories

import com.archeonotex.report.models.Report
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ReportRepository : JpaRepository<Report, UUID> {
    fun findAllByProjectId(projectId: UUID): List<Report>
}