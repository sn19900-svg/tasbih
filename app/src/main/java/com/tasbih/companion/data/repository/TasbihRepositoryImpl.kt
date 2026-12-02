package com.tasbih.companion.data.repository

import com.tasbih.companion.core.database.DhikrDao
import com.tasbih.companion.core.database.DhikrEntity
import com.tasbih.companion.core.database.StatsDao
import com.tasbih.companion.core.platform.TimeProvider
import com.tasbih.companion.domain.model.DayStat
import com.tasbih.companion.domain.model.Dhikr
import com.tasbih.companion.domain.model.DhikrTotal
import com.tasbih.companion.domain.repository.TasbihRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TasbihRepositoryImpl @Inject constructor(
    private val dhikrDao: DhikrDao,
    private val statsDao: StatsDao,
    private val time: TimeProvider
) : TasbihRepository {

    override fun observeDhikr(): Flow<List<Dhikr>> =
        dhikrDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override fun observeTodayCount(dhikrId: Long): Flow<Int> =
        statsDao.observeDay(dhikrId, time.today()).map { it ?: 0 }

    override fun observeTotals(): Flow<List<DhikrTotal>> =
        statsDao.observeTotals(time.today()).map { rows ->
            rows.map {
                DhikrTotal(
                    dhikrId = it.dhikrId,
                    title = it.title,
                    total = it.total,
                    today = it.today
                )
            }
        }

    override fun observeDailyStats(fromDay: Long, toDay: Long): Flow<List<DayStat>> =
        statsDao.observeRange(fromDay, toDay).map { rows ->
            rows.map { DayStat(epochDay = it.epochDay, total = it.total) }
        }

    override suspend fun addDhikr(title: String, target: Int): Long {
        val nextOrder = dhikrDao.maxOrder() + 1
        return dhikrDao.insert(
            DhikrEntity(
                title = title,
                target = target,
                isPreset = false,
                createdAt = System.currentTimeMillis(),
                sortOrder = nextOrder
            )
        )
    }

    override suspend fun updateDhikr(id: Long, title: String, target: Int) {
        val current = dhikrDao.byId(id) ?: return
        dhikrDao.update(current.copy(title = title, target = target))
    }

    override suspend fun deleteDhikr(id: Long) {
        dhikrDao.deleteById(id)
    }

    override suspend fun increment(dhikrId: Long, amount: Int): Int {
        statsDao.increment(dhikrId, time.today(), amount)
        return amount
    }

    override suspend fun resetToday(dhikrId: Long) {
        statsDao.resetDay(dhikrId, time.today())
    }

    override suspend fun clearAllHistory() {
        statsDao.clearAll()
    }

    private fun DhikrEntity.toDomain() = Dhikr(
        id = id,
        title = title,
        target = target,
        isPreset = isPreset,
        createdAt = createdAt,
        sortOrder = sortOrder
    )
}
