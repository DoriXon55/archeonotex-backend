package com.archeonotex.auth.services

import com.archeonotex.user.dto.UserLogin
import com.archeonotex.user.dto.UserRegister
import com.archeonotex.user.models.User

interface AuthService {
    fun registerUser(user: UserRegister): User
    fun loginUser(userLogin: UserLogin): User
    fun logout()
    fun refreshToken()
    fun changePassword(password: String)
}