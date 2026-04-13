package com.archeonotex.auth.services

import com.archeonotex.auth.dto.UserProfileResponse
import com.archeonotex.auth.models.User
import com.archeonotex.auth.repositories.UserRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.util.UUID

@Service
@Transactional
class UserService(private val userRepository: UserRepository) {
    fun register(user: User): User {
        return userRepository.save(user)
    }
    fun updateUser(user: User): User {
        return userRepository.save(user)
    }
    fun deleteUser(user: User) {
        userRepository.delete(user)
    }
    fun getUserProfile(userId: UUID) : UserProfileResponse {

        val user = userRepository.findById(userId);
        // TODO
    }

}