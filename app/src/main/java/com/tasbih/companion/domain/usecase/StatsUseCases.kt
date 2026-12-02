package com.tasbih.companion.domain.usecase

import com.tasbih.companion.core.platform.TimeProvider
import com.tasbih.companion.domain.model.DayStat
import com.tasbih.companion.domain.model.DhikrTotal
import com.tasbih.companion.domain.repository.TasbihRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

data class StatsSnapshot(
    val days: List<DayStat> = emptyList(),
    val labels: List<String> = emptyList(),
    val totals: List<DhikrTotal> = emptyList(),
    val today: Int = 0,
    val weekTotal: Int = 0,
    val bestDay: Int = 0,
    val grandTotal: Int = 0
) {
    val chartMax: Int get() = maxOf(bestDay, 1)
}

class ObserveStatsUseCase @Inject constructor(
    private val repo: TasbihRepository,
    private val time: TimeProvider
) {
    operator fun invoke(days: Int = 7): Flow<StatsSnapshot> {
        val to = time.today()
        val from = to - (days - 1)
        return repo.observeDailyStats(from, to)
            .combine(repo.observeTotals()) { daily, totals ->
                val filled = (from..to).map { day ->
                    daily.firstOrNull { it.epochDay == day } ?: DayStat(day, 0)
                }
                StatsSnapshot(
                    days = filled,
                    labels = filled.map { time.shortDay(it.epochDay) },
                    totals = totals.sortedByDescending { it.total },
                    today = filled.last().total,
                    weekTotal = filled.sumOf { it.total },
                    bestDay = filled.maxOfOrNull { it.total } ?: 0,
                    grandTotal = totals.sumOf { it.total }
                )
            }
    }
}

class ClearHistoryUseCase @Inject constructor(
    private val repo: TasbihRepository
) {
    suspend operator fun invoke() = repo.clearAllHistory()
}
