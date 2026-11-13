package com.archeonotex.user.services

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID


@Service
class AccountDeletionService(private val jdbc: JdbcClient) {

    @Transactional
    fun deleteAccount(userId: UUID): Boolean =
        jdbc.sql("DELETE FROM users WHERE id = :id")
            .param("id", userId)
            .update() > 0
}