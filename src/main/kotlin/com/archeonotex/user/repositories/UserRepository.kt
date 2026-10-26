package com.archeonotex.user.repositories

import com.archeonotex.user.models.User
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID



interface UserRepository : JpaRepository<User, UUID> {
    fun findByGoogleSub(googleSub: String): User?
}
