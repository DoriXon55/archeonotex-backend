package com.archeonotex.find.services

import com.archeonotex.find.dtos.AddFindPhotoInput
import com.archeonotex.find.dtos.CreateFindInput
import com.archeonotex.find.dtos.UpdateFindInput
import com.archeonotex.find.models.Find
import com.archeonotex.find.models.FindPhoto
import com.archeonotex.user.models.User
import java.util.UUID

interface FindService {
    fun getFindsForProject(projectId: UUID, user: User) : List<Find>
    fun getFind(id: UUID, user: User) : Find
    fun createFind(input: CreateFindInput, user: User) : Find
    fun updateFind(id: UUID, input: UpdateFindInput, user: User) : Find
    fun deleteFind(id: UUID, user: User) : Boolean
    fun addPhotoToFind(input: AddFindPhotoInput, user: User) : FindPhoto
    fun deletePhotoFind(id: UUID, user: User) : Boolean

}