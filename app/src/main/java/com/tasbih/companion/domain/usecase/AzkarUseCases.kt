package com.tasbih.companion.domain.usecase

import com.tasbih.companion.domain.repository.TasbihRepository
import javax.inject.Inject

class AddCustomDhikrUseCase @Inject constructor(private val repo: TasbihRepository) {
    suspend operator fun invoke(title: String, target: Int): Result<Unit> {
        val clean = title.trim()
        if (clean.length < 2) return Result.failure(IllegalArgumentException("اكتب ذكراً لا يقل عن حرفين"))
        if (target !in 1..10000) return Result.failure(IllegalArgumentException("الهدف بين 1 و 10000"))
        repo.addDhikr(clean, target)
        return Result.success(Unit)
    }
}

class UpdateDhikrUseCase @Inject constructor(private val repo: TasbihRepository) {
    suspend operator fun invoke(id: Long, title: String, target: Int): Result<Unit> {
        val clean = title.trim()
        if (clean.length < 2) return Result.failure(IllegalArgumentException("اكتب ذكراً لا يقل عن حرفين"))
        if (target !in 1..10000) return Result.failure(IllegalArgumentException("الهدف بين 1 و 10000"))
        repo.updateDhikr(id, clean, target)
        return Result.success(Unit)
    }
}

class DeleteDhikrUseCase @Inject constructor(private val repo: TasbihRepository) {
    suspend operator fun invoke(id: Long) = repo.deleteDhikr(id)
}
