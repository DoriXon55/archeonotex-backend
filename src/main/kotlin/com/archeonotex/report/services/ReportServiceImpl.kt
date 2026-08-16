package com.archeonotex.report.services

import com.archeonotex.common.enums.ReportStatus
import com.archeonotex.common.extensions.findOwnedBy
import com.archeonotex.project.repositories.ProjectRepository
import com.archeonotex.report.models.Report
import com.archeonotex.report.repositories.ReportRepository
import com.archeonotex.user.models.User
import graphql.GraphQLException
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.util.Optional
import java.util.UUID


@Transactional
@Service
class ReportServiceImpl(private val reportRepository: ReportRepository,
    private val projectRepository: ProjectRepository) : ReportService {
    override fun createReport(projectId: UUID, user: User): Report {
        val project = projectRepository.findOwnedBy(projectId, user, "Project")

        val report = Report(
            project = project,
            user = user,
            title = "Sprawozdanie — ${project.name}",
            fileKey = UUID.randomUUID().toString(), // TODO NEED TO CHANGE
            status = ReportStatus.DRAFT
        )

        val saved = reportRepository.save(report)


        // TODO: wywołanie generowania DOCX asynchronicznie

        return saved
    }

    override fun getReports(projectId: UUID, user: User): List<Report> {
        projectRepository.findOwnedBy(projectId, user, "Project")
        return reportRepository.findAllByProjectId(projectId)
    }

    override fun getReport(projectId: UUID, reportId: UUID, user: User): Report {
        val report = reportRepository.findOwnedBy(reportId, user, "Report")
        if (report.project.id != projectId) {
            throw GraphQLException("Report does not belong to this project")
        }
        return report
    }

    override fun deleteReport(projectId: UUID, reportId: UUID, user: User): Boolean {
        val report = reportRepository.findOwnedBy(reportId, user, "Report")
        if (report.project.id != projectId) {
            throw GraphQLException("Report does not belong to this project")
        }
        reportRepository.delete(report)
        return true
    }

}