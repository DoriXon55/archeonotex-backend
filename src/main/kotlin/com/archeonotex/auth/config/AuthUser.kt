package com.archeonotex.auth.config

import java.util.UUID

/**
 * The logged-in user as seen by controllers: `@AuthenticationPrincipal user: AuthUser`.
 *
 * Built from the access token alone (its subject is the user ID), so a request does not need
 * a database query to find out who is calling. Replaces UserPrincipal / UserDetailsService.
 */
data class AuthUser(val id: UUID)
