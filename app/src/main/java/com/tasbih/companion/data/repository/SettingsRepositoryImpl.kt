package com.tasbih.companion.data.repository

import com.tasbih.companion.core.datastore.SettingsDataStore
import com.tasbih.companion.domain.model.AppSettings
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
}
