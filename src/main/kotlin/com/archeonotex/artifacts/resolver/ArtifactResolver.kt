package com.archeonotex.artifacts.resolver

import com.archeonotex.auth.config.UserPrincipal
import com.archeonotex.artifacts.dto.AddArtifactPhotoInput
import com.archeonotex.artifacts.dto.CreateArtifactInput
import com.archeonotex.artifacts.dto.UpdateArtifactInput
import com.archeonotex.artifacts.models.Artifact
import com.archeonotex.artifacts.models.ArtifactPhoto
import com.archeonotex.artifacts.services.ArtifactService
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
class ArtifactResolver(
    private val artifactService: ArtifactService
) {
    @QueryMapping
    fun getFindsForProject(
        @Argument projectId: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : List<Artifact> {
        return artifactService.getFindsForProject(projectId, principal.user)
    }

    @QueryMapping
    fun getFind(
        @Argument id: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Artifact
    {
        return artifactService.getFind(id, principal.user)
    }

    @MutationMapping
    fun createFind(
        @Argument input: CreateArtifactInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Artifact {
        return artifactService.createFind(input, principal.user)
    }

    @MutationMapping
    fun updateFind(
        @Argument id: UUID,
        @Argument input: UpdateArtifactInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Artifact {
        return artifactService.updateFind(id, input, principal.user)
    }

    @MutationMapping
    fun addPhotoToFind(
        @Argument input: AddArtifactPhotoInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : ArtifactPhoto {
        return artifactService.addPhotoToFind(input, principal.user)
    }

    @MutationMapping
    fun deletePhotoFind(
        @Argument id: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Boolean {
        return artifactService.deletePhotoArtifact(id, principal.user)
    }

}