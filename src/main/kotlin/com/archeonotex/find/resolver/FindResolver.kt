package com.archeonotex.find.resolver

import com.archeonotex.auth.config.UserPrincipal
import com.archeonotex.find.dto.AddFindPhotoInput
import com.archeonotex.find.dto.CreateFindInput
import com.archeonotex.find.dto.UpdateFindInput
import com.archeonotex.find.models.Find
import com.archeonotex.find.models.FindPhoto
import com.archeonotex.find.services.FindService
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.stereotype.Controller
import java.util.UUID


/**
 * GraphQL Controller for handling operations related to archaeological finds.
 * Exposes queries and mutations to the frontend and secures them using [AuthenticationPrincipal].
 */
@Controller
class FindResolver(
    private val findService: FindService
) {
    @QueryMapping
    fun getFindsForProject(
        @Argument projectId: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : List<Find> {
        return findService.getFindsForProject(projectId, principal.user)
    }

    @QueryMapping
    fun getFind(
        @Argument id: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Find
    {
        return findService.getFind(id, principal.user)
    }

    @MutationMapping
    fun createFind(
        @Argument input: CreateFindInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Find {
        return findService.createFind(input, principal.user)
    }

    @MutationMapping
    fun updateFind(
        @Argument id: UUID,
        @Argument input: UpdateFindInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Find {
        return findService.updateFind(id, input, principal.user)
    }

    @MutationMapping
    fun addPhotoToFind(
        @Argument input: AddFindPhotoInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : FindPhoto {
        return findService.addPhotoToFind(input, principal.user)
    }

    @MutationMapping
    fun deletePhotoFind(
        @Argument id: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Boolean {
        return findService.deletePhotoFind(id, principal.user)
    }

}