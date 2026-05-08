package com.archeonotex.user.repositories

import com.archeonotex.user.models.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.data.repository.query.QueryByExampleExecutor
import org.springframework.graphql.data.GraphQlRepository
import java.util.Optional
import java.util.UUID



@GraphQlRepository
interface UserRepository : JpaRepository<User, UUID>, QueryByExampleExecutor<User> {
    fun findByEmail(email: String): User?
    fun findByUsername(username: String): Optional<User>

    fun existsByEmail(email: String): Boolean
    @Query("SELECT u FROM USER u WHERE u.email = :email AND u.password = :password")
    fun findByEmailAndPassword(@Param("email") email: String, @Param("password") password: String): Optional<User>

    @Query("SELECT u FROM USER u WHERE u.username = :username AND u.password = :password")
    fun findByUsernameAndPassword(@Param("username") username: String, @Param("password") password: String): Optional<User>
}