package com.archeonotex.user.controllers

import com.archeonotex.auth.config.AuthUser
import com.archeonotex.user.services.AccountDeletionService
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("/users")
class UserController(private val accountDeletion: AccountDeletionService) {

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteMyAccount(@AuthenticationPrincipal user: AuthUser) {
        accountDeletion.deleteAccount(user.id)
    }
}