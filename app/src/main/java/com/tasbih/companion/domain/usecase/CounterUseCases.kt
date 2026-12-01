package com.tasbih.companion.domain.usecase

import com.tasbih.companion.domain.model.Dhikr
import com.tasbih.companion.domain.model.DhikrProgress
import com.tasbih.companion.domain.repository.SettingsRepository
import com.tasbih.companion.domain.repository.TasbihRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

data class CounterState(
    val dhikr: Dhikr? = null,
    val todayCount: Int = 0,
    val allDhikr: List<Dhikr> = emptyList(),
    val vibrationEnabled: Boolean = true
) {
    val progress: Float
        get() = if (dhikr == null || dhikr.target <= 0) 0f
        else (todayCount.toFloat() / dhikr.target.toFloat()).coerceIn(0f, 1f)
    val reachedTarget: Boolean
        get() = dhikr != null && dhikr.target > 0 && todayCount >= dhikr.target
}

class ObserveCounterStateUseCase @Inject constructor(
    private val repo: TasbihRepository,
    private val settings: SettingsRepository
) {
    operator fun invoke(): Flow<CounterState> =
        combine(repo.observeDhikr(), settings.settings) { list, cfg ->
            val activeId = cfg.activeDhikrId?.takeIf { id -> list.any { it.id == id } }
            val chosen = list.firstOrNull { it.id == activeId } ?: list.firstOrNull()
            Triple(chosen, list, cfg.vibrationEnabled)
        }.flatMapLatest { (chosen, list, vibration) ->
            if (chosen == null) {
                flowOf(CounterState(allDhikr = list, vibrationEnabled = vibration))
            } else {
                repo.observeTodayCount(chosen.id).map { count ->
                    CounterState(
                        dhikr = chosen,
                        todayCount = count,
                        allDhikr = list,
                        vibrationEnabled = vibration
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
        combine(
            repo.observeTodayCount(dhikr.id),
            repo.observeTotals()
        ) { today, totals ->
            DhikrProgress(
                dhikr = dhikr,
                todayCount = today,
                totalCount = totals.firstOrNull { it.dhikrId == dhikr.id }?.total ?: 0
            )
        }
}
