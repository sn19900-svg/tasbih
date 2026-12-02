package com.tasbih.companion.domain.usecase

import com.tasbih.companion.domain.model.DhikrProgress
import com.tasbih.companion.domain.repository.TasbihRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class ObserveAzkarListUseCase @Inject constructor(
    private val repo: TasbihRepository
) {
    operator fun invoke(): Flow<List<DhikrProgress>> =
        combine(repo.observeDhikr(), repo.observeTotals()) { list, totals ->
            list.map { dhikr ->
                val row = totals.firstOrNull { it.dhikrId == dhikr.id }
                DhikrProgress(
                    dhikr = dhikr,
                    todayCount = row?.today ?: 0,
                    totalCount = row?.total ?: 0
                )
            }
        }
}
