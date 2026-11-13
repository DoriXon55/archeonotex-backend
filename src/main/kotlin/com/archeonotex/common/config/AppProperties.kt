package com.archeonotex.common.config

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

/**
 * Application settings from application.yaml (prefix "app").
 *
 * Bound once at startup. A missing or invalid value stops the application immediately,
 * instead of failing later (e.g. rejecting every Google login because of a wrong client ID).
 */
@ConfigurationProperties(prefix = "app")
data class AppProperties(
    val google: Google,
    val jwt: Jwt,
) {
    data class Google(
        /** OAuth client ID of type "Web" - the same value the Android app passes as serverClientId. */
        val clientId: String,
    ) {
        init {
            require(clientId.isNotBlank()) { "app.google.client-id must be set" }
        }
    }

    data class Jwt(
        /** HMAC key for signing access tokens; HS256 needs at least 32 bytes. */
        val secret: String,
        val accessTokenTtl: Duration,
        val refreshTokenTtl: Duration,
    ) {
        init {
            require(secret.toByteArray(Charsets.UTF_8).size >= 32) { "app.jwt.secret must have at least 32 bytes" }
        }
    }
}