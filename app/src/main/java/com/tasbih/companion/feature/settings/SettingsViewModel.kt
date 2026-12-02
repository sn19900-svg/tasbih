package com.tasbih.companion.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tasbih.companion.domain.model.AppSettings
import com.tasbih.companion.domain.model.ThemeMode
import com.tasbih.companion.domain.usecase.ClearHistoryUseCase
import com.tasbih.companion.domain.usecase.ObserveSettingsUseCase
import com.tasbih.companion.domain.usecase.UpdateSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeSettings: ObserveSettingsUseCase,
    private val updateSettings: UpdateSettingsUseCase,
    private val clearHistory: ClearHistoryUseCase
) : ViewModel() {

    val settings: StateFlow<AppSettings> = observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun setVibration(enabled: Boolean) {
        viewModelScope.launch {
            updateSettings.setVibration(enabled)
            _messages.tryEmit(if (enabled) "تم تفعيل الاهتزاز" else "تم إيقاف الاهتزاز")
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { updateSettings.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            updateSettings.setDynamicColor(enabled)
            _messages.tryEmit(if (enabled) "ألوان النظام مفعّلة" else "ألوان التطبيق الأصلية")
        }
    }

    fun setDailyGoal(goalText: String) {
        val goal = goalText.toIntOrNull()
        if (goal == null || goal !in 1..100000) {
            _messages.tryEmit("أدخل رقماً بين 1 و 100000")
            return
        }
        viewModelScope.launch {
            updateSettings.setDailyGoal(goal)
            _messages.tryEmit("تم حفظ الهدف اليومي")
        }
    }

    fun wipeHistory() {
        viewModelScope.launch {
            clearHistory()
            _messages.tryEmit("تم مسح كل السجل")
        }
    }
}
