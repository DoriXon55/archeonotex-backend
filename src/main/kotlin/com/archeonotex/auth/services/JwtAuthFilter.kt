package com.archeonotex.auth.services

import com.archeonotex.user.repositories.UserRepository
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.web.filter.OncePerRequestFilter


/**
 * Filter that intercepts every HTTP request and authenticates the user
 * based on the JWT token from the Authorization header.
 *
 * @property jwtService for token validation and data extraction
 * @property userDetailsService for loading user by email
 */
class JwtAuthFilter(private val jwtService: JwtService,
    private val userDetailsService: UserDetailsService) : OncePerRequestFilter() {


    /**
     * Reads the Bearer token from the Authorization header,
     * validates it and sets the authentication in SecurityContext.
     */
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val header = request.getHeader("Authorization")
        if (header != null && header.startsWith("Bearer ")) {
            val token = header.substring(7)
            if (jwtService.isValid(token)) {
                val email = jwtService.extractEmail(token)
                val user = userDetailsService.loadUserByUsername(email)
                val authentication = UsernamePasswordAuthenticationToken(user, null, user.authorities)

                authentication.details = WebAuthenticationDetailsSource().buildDetails(request)
                SecurityContextHolder.getContext().authentication = authentication
            }
        }
        filterChain.doFilter(request, response)
    }


}