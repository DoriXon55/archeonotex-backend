package com.archeonotex.user.services

import com.archeonotex.user.models.User
import com.archeonotex.user.repositories.UserRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.util.Optional

@Service
@Transactional
class UserServiceImpl(private val userRepository: UserRepository) : UserService {
    override fun findById(id: String): Optional<User> {
        TODO("Not yet implemented")
    }

    override fun updateUser(
        id: String,
        user: User
    ): User {
        TODO("Not yet implemented")
    }

    override fun deleteUser(id: String) {
        TODO("Not yet implemented")
    }


}