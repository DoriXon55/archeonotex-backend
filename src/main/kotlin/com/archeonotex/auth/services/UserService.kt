package com.archeonotex.auth.services

import com.archeonotex.auth.models.User
import java.util.Optional
import java.util.UUID

interface UserService {
    fun register(user: User): User
    fun updateUser(user: User): User
    fun deleteUser(user: User)
    fun getUserById(id: UUID): User?
}