package com.archeonotex.subscription

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.Optional
import java.util.UUID

interface SubscriptionRepository : JpaRepository<Subscription, UUID> {

    @Query("SELECT s FROM Subscription s WHERE s.userId = :userId ORDER BY s.createdAt DESC LIMIT 1")
    fun findByUserId(@Param("userId") userId: UUID): Optional<Subscription>

    @Query("SELECT CASE WHEN COUNT(s) THEN true ELSE false END FROM Subscription s WHERE s.id = :subscriptionId")
    fun checkSubscription(@Param("subscriptionId") subscriptionId: UUID): Boolean

    @Query("SELECT s.type FROM Subscription s WHERE s.id = :subscriptionId")
    fun getTypeOfSubscription(subscriptionId: UUID): Int?
}