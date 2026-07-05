package com.archeonotex.common.interfaces

import com.archeonotex.user.models.User
import java.util.UUID

interface Ownable {
    val id: UUID?
    val user: User
}