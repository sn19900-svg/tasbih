package com.tasbih.companion.domain.repository

import com.tasbih.companion.domain.model.Dhikr
import com.tasbih.companion.domain.model.DhikrTotal
import com.tasbih.companion.domain.model.DayStat
import kotlinx.coroutines.flow.Flow

interface TasbihRepository {

    fun observeDhikr(): Flow<List<Dhikr>>

    fun observeTodayCount(dhikrId: Long): Flow<Int>

    fun observeTotals(): Flow<List<DhikrTotal>>

    fun observeDailyStats(fromDay: Long, toDay: Long): Flow<List<DayStat>>

    suspend fun addDhikr(title: String, target: Int): Long

    suspend fun updateDhikr(id: Long, title: String, target: Int)

    suspend fun deleteDhikr(id: Long)

    suspend fun increment(dhikrId: Long, amount: Int = 1): Int

    suspend fun resetToday(dhikrId: Long)

    suspend fun clearAllHistory()
}
