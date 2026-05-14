package com.archeonotex.category.services

import com.archeonotex.category.dto.CategoryCreateInput
import com.archeonotex.category.dto.CategoryUpdateInput
import com.archeonotex.category.models.Category
import com.archeonotex.category.repositories.CategoryRepository
import com.archeonotex.project.repositories.ProjectRepository
import com.archeonotex.user.models.User
import graphql.GraphQLException
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.util.UUID


/**
 * Implementation of [CategoryService].
 * Interacts with [CategoryRepository] and [ProjectRepository] for database operations.
 * Implements Zero Trust security architecture by validating user ownership on every request.
 */
@Service
@Transactional
class CategoryServiceImpl(
    private val categoryRepository: CategoryRepository,
    private val projectRepository: ProjectRepository
) : CategoryService {
    override fun getCategoriesForProject(
        projectId: UUID,
        user: User
    ): List<Category> {
        val project = projectRepository.findById(projectId).orElseThrow{
            GraphQLException("Project does not exists")
        }

        if (project.user.id == user.id) {
            return categoryRepository.findAllByProjectId(projectId)
        } else {
            throw GraphQLException("You don't have permission to access this project")
        }


    }

    override fun createCategory(
        input: CategoryCreateInput,
        user: User
    ): Category {

        val project = projectRepository.findById(input.projectId)
            .orElseThrow { GraphQLException("Project not found") }

        if (project.user.id != user.id) {
            throw GraphQLException("You don't have permission to add categories to this project")
        }

        val createCategory = Category(
            user = user,
            project = project,
            name = input.name,
            color = input.color,
            icon = input.icon,
        )

        return categoryRepository.save(createCategory)
    }

    override fun deleteCategory(
        categoryId: UUID,
        user: User
    ): Boolean {
        val category = categoryRepository.findById(categoryId)
            .orElseThrow { GraphQLException("Category not found") }

        if (category.user.id != user.id ) {
            throw GraphQLException("You don't have permission to delete this category")
        }

        categoryRepository.delete(category)
        return true
    }

    override fun updateCategory(
        categoryId: UUID,
        input: CategoryUpdateInput,
        user: User
    ): Category {
        val category = categoryRepository.findById(categoryId)
            .orElseThrow { GraphQLException("Category not found") }

        if (category.user.id != user.id) {
            throw GraphQLException("You don't have permission to update this category")
        }

        input.name?.let { category.name = it }
        input.color?.let { category.color = it }
        input.icon?.let { category.icon = it }


        return categoryRepository.save(category)
    }
}