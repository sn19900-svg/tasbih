package com.tasbih.companion.core.platform

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimeProvider @Inject constructor() {
    fun today(): Long = LocalDate.now().toEpochDay()

    fun range(days: Int): Pair<Long, Long> {
        val to = today()
        return (to - (days - 1)) to to
    }

    fun shortDay(epochDay: Long): String {
        val d = LocalDate.ofEpochDay(epochDay)
        return d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("ar"))
    }

    fun dateLabel(epochDay: Long): String {
        val d = LocalDate.ofEpochDay(epochDay)
        return "${d.dayOfMonth}/${d.monthValue}"
    }
}
