package com.tasbih.companion.core.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "daily_count",
    primaryKeys = ["dhikrId", "epochDay"],
    foreignKeys = [
        ForeignKey(
            entity = DhikrEntity::class,
            parentColumns = ["id"],
            childColumns = ["dhikrId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("epochDay")]
)
data class DailyCountEntity(
    val dhikrId: Long,
    val epochDay: Long,
    val count: Int
)

data class DayTotalRow(val epochDay: Long, val total: Int)

data class DhikrTotalRow(val dhikrId: Long, val title: String, val total: Int)

@Dao
interface StatsDao {

    @Query(
        """
        INSERT INTO daily_count(dhikrId, epochDay, count)
        VALUES (:dhikrId, :day, :amount)
        ON CONFLICT(dhikrId, epochDay)
        DO UPDATE SET count = count + :amount
        """
    )
    suspend fun increment(dhikrId: Long, day: Long, amount: Int)

    @Query("SELECT count FROM daily_count WHERE dhikrId = :dhikrId AND epochDay = :day")
    fun observeDay(dhikrId: Long, day: Long): Flow<Int?>

    @Query("SELECT epochDay, SUM(count) AS total FROM daily_count WHERE epochDay BETWEEN :from AND :to GROUP BY epochDay ORDER BY epochDay ASC")
    fun observeRange(from: Long, to: Long): Flow<List<DayTotalRow>>

    @Query(
        """
        SELECT d.id AS dhikrId, d.title AS title, COALESCE(SUM(c.count), 0) AS total
        FROM dhikr d LEFT JOIN daily_count c ON c.dhikrId = d.id
        GROUP BY d.id, d.title
        """
    )
    fun observeTotals(): Flow<List<DhikrTotalRow>>

    @Query("UPDATE daily_count SET count = 0 WHERE dhikrId = :dhikrId AND epochDay = :day")
    suspend fun resetDay(dhikrId: Long, day: Long)

    @Query("DELETE FROM daily_count")
    suspend fun clearAll()
}
