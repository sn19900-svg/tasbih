package com.tasbih.companion.feature.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tasbih.companion.core.platform.TimeProvider
import com.tasbih.companion.domain.usecase.ObserveStatsUseCase
import com.tasbih.companion.domain.usecase.StatsSnapshot
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val observeStats: ObserveStatsUseCase,
    private val time: TimeProvider
) : ViewModel() {

    private val _range = MutableStateFlow(7)
    val range: StateFlow<Int> = _range.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val snapshot: StateFlow<StatsSnapshot> = _range
        .flatMapLatest { days -> observeStats(days) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsSnapshot()
        )

    fun setRange(days: Int) {
        _range.value = days
    }

    fun labelFor(epochDay: Long): String =
        if (_range.value > 10) time.dateLabel(epochDay) else time.shortDay(epochDay)
}
