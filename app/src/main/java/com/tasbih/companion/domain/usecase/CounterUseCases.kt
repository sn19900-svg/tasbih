package com.tasbih.companion.domain.usecase

import com.tasbih.companion.core.platform.TimeProvider
import com.tasbih.companion.domain.model.Dhikr
import com.tasbih.companion.domain.model.DhikrProgress
import com.tasbih.companion.domain.repository.SettingsRepository
import com.tasbih.companion.domain.repository.TasbihRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

data class CounterState(
    val dhikr: Dhikr? = null,
    val todayCount: Int = 0,
    val todayAll: Int = 0,
    val allDhikr: List<Dhikr> = emptyList(),
    val vibrationEnabled: Boolean = true,
    val dailyGoal: Int = 1000
) {
    val progress: Float
        get() = if (dhikr == null || dhikr.target <= 0) 0f
        else (todayCount.toFloat() / dhikr.target.toFloat()).coerceIn(0f, 1f)

    val reachedTarget: Boolean
        get() = dhikr != null && dhikr.target > 0 && todayCount >= dhikr.target

    val cycle: Int
        get() = if (dhikr == null || dhikr.target <= 0) 1 else (todayCount / dhikr.target) + 1

    val goalProgress: Float
        get() = if (dailyGoal <= 0) 0f
        else (todayAll.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)
}

private data class CounterConfig(
    val chosen: Dhikr?,
    val all: List<Dhikr>,
    val vibration: Boolean,
    val goal: Int
)

class ObserveCounterStateUseCase @Inject constructor(
    private val repo: TasbihRepository,
    private val settings: SettingsRepository,
    private val time: TimeProvider
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<CounterState> =
        combine(repo.observeDhikr(), settings.settings) { list, cfg ->
            val activeId = cfg.activeDhikrId?.takeIf { id -> list.any { it.id == id } }
            CounterConfig(
                chosen = list.firstOrNull { it.id == activeId } ?: list.firstOrNull(),
                all = list,
                vibration = cfg.vibrationEnabled,
                goal = cfg.dailyGoal
            )
        }.flatMapLatest { conf ->
            val chosen = conf.chosen
            if (chosen == null) {
                flowOf(
                    CounterState(
                        allDhikr = conf.all,
                        vibrationEnabled = conf.vibration,
                        dailyGoal = conf.goal
                    )
                )
            } else {
                val today = time.today()
                combine(
                    repo.observeTodayCount(chosen.id),
                    repo.observeDailyStats(today, today)
                ) { dhikrCount, daily ->
                    CounterState(
                        dhikr = chosen,
                        todayCount = dhikrCount,
                        todayAll = daily.sumOf { it.total },
                        allDhikr = conf.all,
                        vibrationEnabled = conf.vibration,
                        dailyGoal = conf.goal
                    )
                }
            }
        }
}

class IncrementTasbihUseCase @Inject constructor(
    private val repo: TasbihRepository
) {
    suspend operator fun invoke(dhikrId: Long): Int = repo.increment(dhikrId, 1)
}

class SelectDhikrUseCase @Inject constructor(
    private val settings: SettingsRepository
) {
    suspend operator fun invoke(id: Long) = settings.setActiveDhikr(id)
}

class ResetTodayUseCase @Inject constructor(
    private val repo: TasbihRepository
) {
    suspend operator fun invoke(dhikrId: Long) = repo.resetToday(dhikrId)
}

class ObserveProgressForUseCase @Inject constructor(
    private val repo: TasbihRepository
) {
    operator fun invoke(dhikr: Dhikr): Flow<DhikrProgress> =
        repo.observeTotals().map { totals ->
            val row = totals.firstOrNull { it.dhikrId == dhikr.id }
            DhikrProgress(
                dhikr = dhikr,
                todayCount = row?.today ?: 0,
                totalCount = row?.total ?: 0
            )
        }
}
