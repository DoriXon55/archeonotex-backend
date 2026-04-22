package com.archeonotex.user.resolver

import com.archeonotex.user.services.UserService
import org.springframework.stereotype.Controller

@Controller
class UserResolver(private val userService: UserService) {


}