package com.archeonotex.auth.services

import com.archeonotex.auth.models.User
import com.archeonotex.auth.repositories.UserRepository
import jakarta.transaction.Transactional
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import java.util.Optional
import java.util.UUID

@Service
@Transactional
class UserServiceImpl(private val userRepository: UserRepository) : UserService {

    override fun register(user: User): User {
        return userRepository.save(user)
    }

    override fun updateUser(user: User): User {
        return userRepository.save(user)
    }

    override fun deleteUser(user: User) {
        userRepository.delete(user)
    }

    override fun getUserById(id: UUID): User? {
        return userRepository.findByIdOrNull(id);
    }


}