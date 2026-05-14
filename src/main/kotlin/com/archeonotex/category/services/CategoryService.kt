package com.archeonotex.category.services

import com.archeonotex.category.dto.CategoryCreateInput
import com.archeonotex.category.dto.CategoryUpdateInput
import com.archeonotex.category.models.Category
import com.archeonotex.user.models.User
import java.util.UUID


/**
 * Service responsible for managing archaeological categories (tags).
 * Handles business logic, data persistence, and strict security checks
 * to ensure users can only access and modify their own data.
 */
interface CategoryService {

    /**
     * Retrieves all categories assigned to a specific project.
     * Verifies if the authenticated user is the owner of the project.
     *
     * @param projectId the ID of the project
     * @param user the authenticated user requesting the categories
     * @return a list of [Category] entities belonging to the project
     * @throws graphql.GraphQLException if the project is not found or user lacks permission
     */
    fun getCategoriesForProject(projectId: UUID, user: User) : List<Category>

    /**
     * Creates a new category for a specific project.
     * Verifies if the authenticated user owns the target project before creation.
     *
     * @param input the data transfer object containing category details and target project ID
     * @param user the authenticated user creating the category
     * @return the newly saved [Category] entity
     * @throws graphql.GraphQLException if the project is not found or user lacks permission
     */
    fun createCategory(input: CategoryCreateInput, user: User) : Category

    /**
     * Deletes an existing category.
     * Verifies if the authenticated user is the actual owner of the category.
     *
     * @param categoryId the ID of the category to delete
     * @param user the authenticated user requesting the deletion
     * @return true if deletion was successful
     * @throws graphql.GraphQLException if the category is not found or user lacks permission
     */
    fun deleteCategory(categoryId: UUID, user: User) : Boolean

    /**
     * Updates an existing category using partial update logic (only non-null fields are updated).
     * Verifies if the authenticated user is the actual owner of the category.
     *
     * @param categoryId the ID of the category to update
     * @param input the data transfer object containing optional fields to update
     * @param user the authenticated user requesting the update
     * @return the updated [Category] entity
     * @throws graphql.GraphQLException if the category is not found or user lacks permission
     */
    fun updateCategory(categoryId: UUID, input: CategoryUpdateInput, user: User): Category
}