package com.tasbih.companion.domain.usecase

import com.tasbih.companion.core.platform.TimeProvider
import com.tasbih.companion.domain.repository.TasbihRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveDailyTotalUseCase @Inject constructor(
    private val repo: TasbihRepository,
    private val time: TimeProvider
) {
    operator fun invoke(): Flow<Int> {
        val today = time.today()
        return repo.observeDailyStats(today, today).map { rows -> rows.sumOf { it.total } }
    }
}
