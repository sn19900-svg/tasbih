package com.tasbih.companion.domain.model

data class Dhikr(
    val id: Long,
    val title: String,
    val target: Int,
    val isPreset: Boolean,
    val createdAt: Long,
    val sortOrder: Int
)

data class DhikrProgress(
    val dhikr: Dhikr,
    val todayCount: Int,
    val totalCount: Int
) {
    val percent: Float
        get() = if (dhikr.target <= 0) 0f
        else (todayCount.toFloat() / dhikr.target.toFloat()).coerceIn(0f, 1f)
    val reachedTarget: Boolean
        get() = dhikr.target > 0 && todayCount >= dhikr.target
}
