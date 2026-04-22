package com.archeonotex.auth.services

import com.archeonotex.user.dto.UserLogin
import com.archeonotex.user.dto.UserRegister
import com.archeonotex.user.models.User
import com.archeonotex.user.repositories.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service


@Service
class AuthServiceImpl(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) : AuthService {

    // Register method
    override fun registerUser(user: UserRegister): User {
        if (userRepository.findByEmail(user.email) != null) {
            throw IllegalArgumentException("User with this email already exists")
        }
        val newUser = User(
            email = user.email,
            passwordHash = passwordEncoder.encode(user.password),
            fullName = user.fullName,
        )
        return userRepository.save(newUser)

    }


    // Login method
    override fun loginUser(userLogin: UserLogin): User {
        val user = userRepository.findByEmail(userLogin.email)
        val password = passwordEncoder.encode(user?.passwordHash)


        if (userLogin.password == password && user != null)
        {
            // TODO tutaj bym musiał zwracać JWT token
        } else {
            throw IllegalArgumentException("Invalid user password or email")
        }

        return user; // TODO
    }

    override fun logout() {
        TODO("Not yet implemented")
    }

    override fun refreshToken() {
        TODO("Not yet implemented")
    }

    override fun changePassword(password: String) {
        TODO("Not yet implemented")
    }


}