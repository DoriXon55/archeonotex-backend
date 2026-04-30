package com.archeonotex.auth.services

import com.archeonotex.user.repositories.UserRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service


@Service
class GoogleAuthService(
    private val userRepository: UserRepository,
    private val jwtService: JwtService,

    @Value("\${google.client-id}")
    private val googleClientId: String,

) {

    



}