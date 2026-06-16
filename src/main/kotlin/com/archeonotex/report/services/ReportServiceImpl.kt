package com.archeonotex.report.services

import com.archeonotex.report.repositories.ReportRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service


@Transactional
@Service
class ReportServiceImpl(private val reportRepository: ReportRepository) : ReportService {

}