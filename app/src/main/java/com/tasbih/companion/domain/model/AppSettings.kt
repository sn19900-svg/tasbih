package com.tasbih.companion.domain.model

enum class ThemeMode {
    SYSTEM, LIGHT, DARK;

    companion object {
        fun fromRaw(raw: String?): ThemeMode =
            values().firstOrNull { it.name == raw } ?: SYSTEM
    }
}

data class AppSettings(
    val vibrationEnabled: Boolean = true,
    val dailyGoal: Int = 1000,
    val activeDhikrId: Long? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true
)
