package com.archeonotex.auth.config

import com.archeonotex.auth.services.JwtAuthFilter
import com.archeonotex.auth.services.UserDetailsServiceImpl
import com.archeonotex.user.repositories.UserRepository
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter



/**
 * Spring Security configuration.
 * Disables sessions, enables JWT-based stateless authentication
 * and method-level authorization via [@PreAuthorize].
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig {


    /**
     * Configures the security filter chain.
     * /graphql and /graphiql are publicly accessible —
     * actual authorization is handled by @PreAuthorize on resolvers.
     *
     * @param http the HttpSecurity builder
     * @param jwtAuthFilter JWT filter injected by Spring
     * @return configured [SecurityFilterChain]
     */
    @Bean
    fun filterChain(http: HttpSecurity, jwtAuthFilter: JwtAuthFilter): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .authorizeHttpRequests {
                it.requestMatchers("/graphql").permitAll()
                it.requestMatchers("/graphiql").permitAll()
                it.anyRequest().authenticated()
            }
            .sessionManagement {
                it.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            }
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter::class.java)
        return http.build()
    }

    /**
     * Password encoder bean using BCrypt hashing algorithm.
     *
     * @return [BCryptPasswordEncoder] instance
     */
    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()


    @Bean
    fun userDetailsService(userRepository: UserRepository) : UserDetailsService = UserDetailsServiceImpl(userRepository)

    @Bean
    fun googleIdTokenVerifier(@Value(value = "\${google.client-id") clientId: String) : GoogleIdTokenVerifier{
        return GoogleIdTokenVerifier.Builder(NetHttpTransport(), GsonFactory())
            .setAudience(listOf(clientId))
            .build()
    }


}