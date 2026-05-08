package com.archeonotex.auth.services

import com.archeonotex.auth.config.UserPrincipal
import com.archeonotex.user.repositories.UserRepository
import org.springframework.cache.annotation.Cacheable
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service


/**
 * Implementation of [UserDetailsService] that loads user data from the database.
 * Used by Spring Security during JWT token validation
 *
 * @property userRepository for fetching user by email
 */

class UserDetailsServiceImpl(private val userRepository: UserRepository) : UserDetailsService {


    /**
     * Loads user by email and wraps it in [UserPrincipal]
     *
     * @param username the user's email address
     * @return [UserPrincipal] wrapping the found user
     * @throws UsernameNotFoundException if no user with given email exists
     */

    @Cacheable(value = ["userDetails"], key = "#username")
    override fun loadUserByUsername(username: String): UserDetails = userRepository.findByEmail(username)
        ?.let { UserPrincipal(it) }
        ?: throw UsernameNotFoundException("User not found: $username")
}