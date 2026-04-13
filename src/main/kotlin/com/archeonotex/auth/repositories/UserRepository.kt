package com.archeonotex.auth.repositories

import com.archeonotex.auth.models.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.Optional
import java.util.UUID

interface UserRepository : JpaRepository<User, UUID> {
    fun findByEmail(email: String): Optional<User>
    fun findByUsername(username: String): Optional<User>


    @Query("SELECT u FROM USER u WHERE u.email = :email AND u.password = :password")
    fun findByEmailAndPassword(@Param("email") email: String, @Param("password") password: String): Optional<User>

    @Query("SELECT u FROM USER u WHERE u.username = :username AND u.password = :password")
    fun findByUsernameAndPassword(@Param("username") username: String, @Param("password") password: String): Optional<User>
}