package com.archeonotex.auth.config

import com.archeonotex.auth.services.JwtAuthFilter
import com.archeonotex.auth.services.JwtService
import com.archeonotex.common.config.AppProperties
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.HttpStatusEntryPoint
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

/**
 * Spring Security configuration: stateless JWT authentication for a REST API used only by the mobile app.
 *
 * - everything under /auth is public (login, token refresh, logout work without an access token),
 * - actuator health and metrics are public, but live on the management port (8081) that is not published outside Docker,
 * - everything else requires a valid access token.
 */
@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(AppProperties::class)
class SecurityConfig {

    @Bean
    fun filterChain(http: HttpSecurity, jwtService: JwtService): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .httpBasic { it.disable() }
            .formLogin { it.disable() }
            .logout { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests {
                it.requestMatchers("/auth/**").permitAll()
                it.requestMatchers("/actuator/health", "/actuator/prometheus").permitAll()
                it.anyRequest().authenticated()
            }
            .exceptionHandling { it.authenticationEntryPoint(HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)) }
            .addFilterBefore(JwtAuthFilter(jwtService), UsernamePasswordAuthenticationFilter::class.java)
        return http.build()
    }

    /**
     * Verifies Google ID tokens: signature (Google public keys), issuer, expiry and audience.
     * The audience must be the Web client ID, because that is the "aud" of tokens obtained on Android with serverClientId.
     */
    @Bean
    fun googleIdTokenVerifier(properties: AppProperties): GoogleIdTokenVerifier =
        GoogleIdTokenVerifier.Builder(NetHttpTransport(), GsonFactory.getDefaultInstance())
            .setAudience(listOf(properties.google.clientId))
            .build()
}