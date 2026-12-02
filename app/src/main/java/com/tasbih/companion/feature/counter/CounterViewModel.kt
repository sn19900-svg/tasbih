package com.tasbih.companion.feature.counter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tasbih.companion.core.platform.HapticEngine
import com.tasbih.companion.domain.model.Dhikr
import com.tasbih.companion.domain.usecase.IncrementTasbihUseCase
import com.tasbih.companion.domain.usecase.ObserveCounterStateUseCase
import com.tasbih.companion.domain.usecase.ObserveDailyTotalUseCase
import com.tasbih.companion.domain.usecase.ObserveSettingsUseCase
import com.tasbih.companion.domain.usecase.ResetTodayUseCase
import com.tasbih.companion.domain.usecase.SelectDhikrUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CounterUiState(
    val dhikr: Dhikr? = null,
    val count: Int = 0,
    val allDhikr: List<Dhikr> = emptyList(),
    val vibrationEnabled: Boolean = true,
    val dailyGoal: Int = 1000,
    val dailyTotal: Int = 0
) {
    val targetPercent: Float
        get() = if (dhikr == null || dhikr.target <= 0) 0f
        else (count.toFloat() / dhikr.target.toFloat()).coerceIn(0f, 1f)

    val goalPercent: Float
        get() = if (dailyGoal <= 0) 0f
        else (dailyTotal.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)
}

sealed interface CounterEvent {
    data class TargetReached(val title: String) : CounterEvent
    data object ResetDone : CounterEvent
}

@HiltViewModel
class CounterViewModel @Inject constructor(
    observeCounterState: ObserveCounterStateUseCase,
    observeSettings: ObserveSettingsUseCase,
    observeDailyTotal: ObserveDailyTotalUseCase,
    private val incrementTasbih: IncrementTasbihUseCase,
    private val selectDhikr: SelectDhikrUseCase,
    private val resetToday: ResetTodayUseCase,
    private val haptic: HapticEngine
) : ViewModel() {

    val uiState =
        combine(observeCounterState(), observeSettings(), observeDailyTotal()) { c, s, total ->
            CounterUiState(
                dhikr = c.dhikr,
                count = c.todayCount,
                allDhikr = c.allDhikr,
                vibrationEnabled = c.vibrationEnabled,
                dailyGoal = s.dailyGoal,
                dailyTotal = total
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CounterUiState())

    private val _events = MutableSharedFlow<CounterEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<CounterEvent> = _events.asSharedFlow()

    fun onTap() {
        val current = uiState.value.dhikr ?: return
        val before = uiState.value.count
        if (uiState.value.vibrationEnabled) haptic.tick()
        viewModelScope.launch {
            incrementTasbih(current.id)
            val after = before + 1
            if (current.target > 0 && after == current.target) {
                haptic.celebrate()
                _events.tryEmit(CounterEvent.TargetReached(current.title))
            }
        }
    }

    fun choose(dhikr: Dhikr) {
        viewModelScope.launch { selectDhikr(dhikr.id) }
    }

    fun resetTodayCount() {
        val id = uiState.value.dhikr?.id ?: return
        viewModelScope.launch {
            resetToday(id)
            _events.tryEmit(CounterEvent.ResetDone)
        }
    }
}
