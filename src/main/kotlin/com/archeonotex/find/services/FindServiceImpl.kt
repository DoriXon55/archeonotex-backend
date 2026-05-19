package com.archeonotex.find.services

import com.archeonotex.find.models.Find
import com.archeonotex.find.repositories.FindPhotoRepository
import com.archeonotex.find.repositories.FindRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service

@Service
@Transactional
class FindServiceImpl (
    private val findPhotoRepository: FindPhotoRepository,
    private val findRepository: FindRepository
) : FindService {
}