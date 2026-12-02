package com.tasbih.companion.domain.model

data class DayStat(val epochDay: Long, val total: Int)

data class DhikrTotal(
    val dhikrId: Long,
    val title: String,
    val total: Int,
    val today: Int
)
