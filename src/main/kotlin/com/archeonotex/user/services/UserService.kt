package com.archeonotex.user.services

import com.archeonotex.user.models.User
import java.util.Optional

interface UserService {
    fun findById(id: String): Optional<User>
    fun updateUser(id: String, user: User): User
    fun deleteUser(id: String)
}