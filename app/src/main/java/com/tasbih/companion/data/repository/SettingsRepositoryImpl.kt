package com.tasbih.companion.data.repository

import com.tasbih.companion.core.datastore.SettingsDataStore
import com.tasbih.companion.domain.model.AppSettings
import com.tasbih.companion.domain.model.ThemeMode
import com.tasbih.companion.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val store: SettingsDataStore
) : SettingsRepository {

    override val settings: Flow<AppSettings> = store.settings

    override suspend fun setVibration(enabled: Boolean) = store.setVibration(enabled)

    override suspend fun setDailyGoal(goal: Int) = store.setDailyGoal(goal)

    override suspend fun setActiveDhikr(id: Long?) = store.setActiveDhikr(id)

    override suspend fun setThemeMode(mode: ThemeMode) = store.setThemeMode(mode)

    override suspend fun setDynamicColor(enabled: Boolean) = store.setDynamicColor(enabled)
}
