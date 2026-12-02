package com.tasbih.companion.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tasbih.companion.domain.model.AppSettings
import com.tasbih.companion.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "tasbih_settings")

@Singleton
class SettingsDataStore @Inject constructor(
    private val context: Context
) {
    private object Keys {
        val VIBRATION = booleanPreferencesKey("vibration_enabled")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val ACTIVE_DHIKR = longPreferencesKey("active_dhikr_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC = booleanPreferencesKey("dynamic_color")
    }

    val settings: Flow<AppSettings> = context.settingsStore.data.map { prefs ->
        AppSettings(
            vibrationEnabled = prefs[Keys.VIBRATION] ?: true,
            dailyGoal = prefs[Keys.DAILY_GOAL] ?: 1000,
            activeDhikrId = prefs[Keys.ACTIVE_DHIKR],
            themeMode = ThemeMode.fromRaw(prefs[Keys.THEME_MODE]),
            dynamicColor = prefs[Keys.DYNAMIC] ?: true
        )
    }

    suspend fun setVibration(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.VIBRATION] = enabled }
    }

    suspend fun setDailyGoal(goal: Int) {
        context.settingsStore.edit { it[Keys.DAILY_GOAL] = goal }
    }

    suspend fun setActiveDhikr(id: Long?) {
        context.settingsStore.edit { prefs ->
            if (id == null) prefs.remove(Keys.ACTIVE_DHIKR) else prefs[Keys.ACTIVE_DHIKR] = id
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.settingsStore.edit { it[Keys.DYNAMIC] = enabled }
    }
}
