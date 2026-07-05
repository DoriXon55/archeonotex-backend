package com.archeonotex.report.services

import com.archeonotex.report.models.Report
import com.archeonotex.user.models.User
import java.util.UUID


interface ReportService {
    fun createReport(projectId: UUID, user: User) : Report
    fun getReports(projectId: UUID, user: User) : List<Report>
    fun getReport(projectId: UUID, reportId: UUID, user: User) : Report
    fun deleteReport(projectId: UUID, reportId: UUID, user: User) : Boolean
}