package com.archeonotex.common.extensions

import com.archeonotex.common.interfaces.Ownable
import com.archeonotex.user.models.User
import graphql.GraphQLException
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

fun <T : Ownable> JpaRepository<T, UUID>.findOwnedBy(
    id: UUID,
    user: User,
    entityName: String = "Resource"
): T {
    val entity = findById(id).orElseThrow { GraphQLException("$entityName not found") }
    if (entity.user.id != user.id) {
        throw GraphQLException(
            "You don't have permission to access this $entityName"
        )
    }
    return entity
}

fun <T : Any> JpaRepository<T, UUID>.findChecked(
    id: UUID,
    entityName: String = "Resource",
    ownerCheck: (T) -> Boolean
): T {
    val entity = findById(id)
        .orElseThrow { GraphQLException("$entityName not found") }

    if (!ownerCheck(entity)) {
        throw GraphQLException(
            "You don't have permission to access this $entityName"
        )
    }

    return entity
}