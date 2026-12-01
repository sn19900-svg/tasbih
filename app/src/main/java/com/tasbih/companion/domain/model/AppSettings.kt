package com.tasbih.companion.domain.model

data class AppSettings(
    val vibrationEnabled: Boolean = true,
    val dailyGoal: Int = 1000,
    val activeDhikrId: Long? = null
)
