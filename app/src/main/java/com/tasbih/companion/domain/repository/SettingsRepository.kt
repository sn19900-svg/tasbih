package com.tasbih.companion.domain.repository

import com.tasbih.companion.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun setVibration(enabled: Boolean)
    suspend fun setDailyGoal(goal: Int)
    suspend fun setActiveDhikr(id: Long?)
}
