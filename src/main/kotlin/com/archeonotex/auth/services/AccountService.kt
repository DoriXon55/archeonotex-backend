package com.archeonotex.auth.services

import com.archeonotex.user.models.User
import com.archeonotex.user.repositories.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

/**
 * Finds or creates the account for a verified Google identity.
 */
@Service
class AccountService(private val userRepository: UserRepository) {

    /**
     * Looks the user up by Google "sub"
     * as the identifier, because the e-mail address of an account can change.
     * On every login the stored e-mail and name are refreshed from the token.
     */
    @Transactional
    fun findOrCreate(identity: GoogleIdentity): User {
        val user = userRepository.findByGoogleSub(identity.sub)
            ?: return userRepository.save(
                User(googleSub = identity.sub, email = identity.email, fullName = identity.fullName),
            )

        val newName = identity.fullName ?: user.fullName
        if (user.email != identity.email || user.fullName != newName) {
            user.email = identity.email
            user.fullName = newName
            user.updatedAt = Instant.now()
        }
        return user
    }
}