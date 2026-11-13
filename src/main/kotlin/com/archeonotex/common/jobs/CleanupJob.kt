package com.archeonotex.common.jobs

import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Configuration
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Configuration
@EnableScheduling
class SchedulingConfig

@Component
class CleanupJob(private val jdbc: JdbcClient) {

    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(cron = "0 30 3 * * *", zone = "Europe/Warsaw")
    @Transactional
    fun cleanUp() {
        val ops = jdbc.sql("DELETE FROM sync_ops WHERE created_at < now() - (:days * interval '1 day')")
            .param("days", SYNC_OPS_RETENTION_DAYS)
            .update()
        val tokens = jdbc.sql("DELETE FROM refresh_tokens WHERE expires_at < now()")
            .update()
        log.info("Cleanup: removed {} sync_ops rows and {} expired refresh tokens", ops, tokens)
    }

    companion object {
        const val SYNC_OPS_RETENTION_DAYS = 180
    }
}