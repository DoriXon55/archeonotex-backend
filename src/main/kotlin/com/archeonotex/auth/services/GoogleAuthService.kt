package com.archeonotex.auth.services

import com.archeonotex.common.enums.AuthProvider
import com.archeonotex.user.models.User
import com.archeonotex.user.repositories.UserRepository
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import graphql.GraphQLException
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class GoogleAuthService(
    private val userRepository: UserRepository,
    @Value("\${google.client-id}")
    private val googleClientId: String,
) {
    private val verifier = GoogleIdTokenVerifier.Builder(NetHttpTransport(), GsonFactory())
        .setAudience(listOf(googleClientId))
        .build()

    @Transactional
    fun verifyAndGetUser(idToken: String): User {
        val googleIdToken = verifier.verify(idToken)
            ?: throw GraphQLException("Invalid google token")

        // 2. Wyciąganie danych
        val payload = googleIdToken.payload
        val email = payload.email
        val name = payload["name"] as String
        val googleUserId = payload.subject

        var user = userRepository.findByEmail(email)

        if (user == null) {
            user = User(
                email = email,
                fullName = name,
                provider = AuthProvider.GOOGLE,
                providerId = googleUserId,
                passwordHash = null
            )
            user = userRepository.save(user)
        }

        return user
    }
}