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
 * GraphQL Controller for handling operations related to archaeological Artifacts.
 * Exposes queries and mutations to the frontend and secures them using [AuthenticationPrincipal].
 */
@Controller
class ArtifactResolver(
    private val artifactService: ArtifactService
) {
    @QueryMapping
    fun getArtifactsForProject(
        @Argument projectId: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : List<Artifact> {
        return artifactService.getArtifactsForProject(projectId, principal.user)
    }

    @QueryMapping
    fun getArtifact(
        @Argument id: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Artifact
    {
        return artifactService.getArtifact(id, principal.user)
    }

    @MutationMapping
    fun createArtifact(
        @Argument input: CreateArtifactInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Artifact {
        return artifactService.createArtifact(input, principal.user)
    }

    @MutationMapping
    fun updateArtifact(
        @Argument id: UUID,
        @Argument input: UpdateArtifactInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Artifact {
        return artifactService.updateArtifact(id, input, principal.user)
    }

    @MutationMapping
    fun addPhotoToArtifact(
        @Argument input: AddArtifactPhotoInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : ArtifactPhoto {
        return artifactService.addPhotoToArtifact(input, principal.user)
    }

    @MutationMapping
    fun deletePhotoArtifact(
        @Argument id: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Boolean {
        return artifactService.deletePhotoArtifact(id, principal.user)
    }

}