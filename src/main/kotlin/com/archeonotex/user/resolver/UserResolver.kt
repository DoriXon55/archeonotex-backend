package com.archeonotex.user.resolver

import com.archeonotex.auth.config.UserPrincipal
import com.archeonotex.common.enums.AuthProvider
import com.archeonotex.user.dto.CreateUserInput
import com.archeonotex.user.dto.UpdateUserInput
import com.archeonotex.user.models.User
import com.archeonotex.user.repositories.UserRepository
import com.archeonotex.user.services.UserService
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Controller
import java.util.UUID

@Controller
class UserResolver(private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder) {

    // QUERY MAPPING -----------------------------------------------------------------------------------------------
    // If user want to check his profile information
    @QueryMapping
    @PreAuthorize("isAuthenticated()")
    fun me(authentication: Authentication): User {
        val principal = authentication.principal as UserPrincipal
        return principal.getUser()
    }
    // ---------------------------------------------------------------------------------------------------------------

    // MUTATIONS MAPPING -----------------------------------------------------------------------------------------------
    @MutationMapping
    fun createUser(@Argument input: CreateUserInput): User {
        val user = User(
            email = input.email,
            fullName = input.fullName,
            passwordHash = input.password?.let { passwordEncoder.encode(it) },
            provider = input.provider ?: AuthProvider.LOCAL,
        )
        return userRepository.save(user)
    }
    @MutationMapping
    fun updateUser(@Argument id: UUID, @Argument input: UpdateUserInput, authentication: Authentication): User {
        val user = userRepository.findById(id).orElseThrow()
        if (user.email != authentication.name
            && !authentication.authorities.any {it.authority == "ROLE_ADMIN" })
        {
            throw AccessDeniedException("You can't touch someone account")
        }
        input.fullName?.let { user.fullName = it }
        input.subscription?.let { user.subscription = it }
        return userRepository.save(user)
    }
    // ---------------------------------------------------------------------------------------------------------------




}