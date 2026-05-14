package com.archeonotex.category.resolver

import com.archeonotex.auth.config.UserPrincipal
import com.archeonotex.category.dto.CategoryCreateInput
import com.archeonotex.category.dto.CategoryUpdateInput
import com.archeonotex.category.models.Category
import com.archeonotex.category.services.CategoryService
import org.springframework.graphql.data.method.annotation.Argument
import org.springframework.graphql.data.method.annotation.MutationMapping
import org.springframework.graphql.data.method.annotation.QueryMapping
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.stereotype.Controller
import java.util.UUID



/**
 * GraphQL Controller (Resolver) for the [Category] entity.
 * Exposes queries and mutations for the mobile application to manage project categories/tags.
 * Utilizes [@AuthenticationPrincipal] to securely inject the currently logged-in user
 * directly from the security context.
 *
 * @property categoryService the service handling core business logic and security for categories
 */
@Controller
class CategoryResolver(
    private val categoryService: CategoryService
) {
    /**
     * Creates a new category and assigns it to a project.
     */
    @MutationMapping
    fun createCategory(
        @Argument input: CategoryCreateInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Category {
        return categoryService.createCategory(input, principal.user)
    }

    /**
     * Updates an existing category.
     * Supports partial updates - the client only needs to send fields that changed.
     */
    @MutationMapping
    fun updateCategory(
        @Argument id: UUID,
        @Argument input: CategoryUpdateInput,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Category {
        return categoryService.updateCategory(id, input, principal.user)
    }

    /**
     * Deletes a category by its ID.
     */
    @MutationMapping
    fun deleteCategory(
        @Argument id: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : Boolean {
        return categoryService.deleteCategory(id, principal.user)
    }

    /**
     * Retrieves all categories associated with a specific project.
     */
    @QueryMapping
    fun getCategoriesForProject(
        @Argument projectId: UUID,
        @AuthenticationPrincipal principal: UserPrincipal
    ) : List<Category> {
        return categoryService.getCategoriesForProject(projectId, principal.user)
    }


}