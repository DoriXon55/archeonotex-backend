package com.archeonotex.auth.config

import com.archeonotex.user.models.User
import org.springframework.security.core.CredentialsContainer
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails


/**
 * Wrapper around [User] entity that adapts it to Spring Security's [UserDetails]
 * Keeps security logic separate from the JPA entity
 *
 * @param user the authenticated user entity
 */
class UserPrincipal(private val user: User) : UserDetails, CredentialsContainer {

    private var password: String? = user.passwordHash
    override fun getAuthorities(): Collection<GrantedAuthority> = listOf(SimpleGrantedAuthority("ROLE_USER"))

    /** Exposes the underlying [User] entity */
    fun getUser(): User = user
    override fun getPassword(): String? = password

    override fun getUsername(): String = user.email

    override fun eraseCredentials() {
        password = null;
    }

    override fun isAccountNonExpired(): Boolean = true
    override fun isAccountNonLocked(): Boolean = true
    override fun isCredentialsNonExpired(): Boolean = true
    override fun isEnabled(): Boolean = true



}