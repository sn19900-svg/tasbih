package com.tasbih.companion.domain.usecase

import com.tasbih.companion.core.platform.TimeProvider
import com.tasbih.companion.domain.model.DayStat
import com.tasbih.companion.domain.model.DhikrTotal
import com.tasbih.companion.domain.repository.TasbihRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

data class StatsSnapshot(
    val days: List<DayStat>,
    val totals: List<DhikrTotal>,
    val today: Int,
    val weekTotal: Int,
    val bestDay: Int,
    val grandTotal: Int
)

class ObserveStatsUseCase @Inject constructor(
    private val repo: TasbihRepository,
    private val time: TimeProvider
) {
    operator fun invoke(days: Int = 7): Flow<StatsSnapshot> {
        val to = time.today()
        val from = to - (days - 1)
        return combine3(
            repo.observeDailyStats(from, to),
            repo.observeTotals()
        ) { daily, totals ->
            val filled = (from..to).map { day ->
                daily.firstOrNull { it.epochDay == day } ?: DayStat(day, 0)
            }
            StatsSnapshot(
                days = filled,
                totals = totals.sortedByDescending { it.total },
                today = filled.last().total,
                weekTotal = filled.sumOf { it.total },
                bestDay = filled.maxOfOrNull { it.total } ?: 0,
                grandTotal = totals.sumOf { it.total }
            )
        }
    }
}

private fun <A, B, R> combine3(
    a: Flow<A>,
    b: Flow<B>,
    transform: suspend (A, B) -> R
): Flow<R> = kotlinx.coroutines.flow.combine(a, b) { x, y -> transform(x, y) }

class ClearHistoryUseCase @Inject constructor(private val repo: TasbihRepository) {
    suspend operator fun invoke() = repo.clearAllHistory()
}
