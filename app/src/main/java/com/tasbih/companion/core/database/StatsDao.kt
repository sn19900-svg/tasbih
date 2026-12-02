package com.tasbih.companion.core.database

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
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
    @ColumnInfo(name = "cnt") val count: Int
)

data class DayTotalRow(val epochDay: Long, val total: Int)

data class DhikrTotalRow(
    val dhikrId: Long,
    val title: String,
    val total: Int,
    val today: Int
)

@Dao
interface StatsDao {

    @Query(
        "INSERT INTO daily_count(dhikrId, epochDay, cnt) VALUES (:dhikrId, :day, :amount) " +
            "ON CONFLICT(dhikrId, epochDay) DO UPDATE SET cnt = cnt + :amount"
    )
    suspend fun increment(dhikrId: Long, day: Long, amount: Int)

    @Query("SELECT cnt FROM daily_count WHERE dhikrId = :dhikrId AND epochDay = :day")
    fun observeDay(dhikrId: Long, day: Long): Flow<Int?>

    @Query(
        "SELECT epochDay, SUM(cnt) AS total FROM daily_count " +
            "WHERE epochDay BETWEEN :from AND :to GROUP BY epochDay ORDER BY epochDay ASC"
    )
    fun observeRange(from: Long, to: Long): Flow<List<DayTotalRow>>

    @Query(
        "SELECT d.id AS dhikrId, d.title AS title, COALESCE(SUM(c.cnt), 0) AS total, " +
            "COALESCE(SUM(CASE WHEN c.epochDay = :day THEN c.cnt ELSE 0 END), 0) AS today " +
            "FROM dhikr d LEFT JOIN daily_count c ON c.dhikrId = d.id GROUP BY d.id, d.title"
    )
    fun observeTotals(day: Long): Flow<List<DhikrTotalRow>>

    @Query("UPDATE daily_count SET cnt = 0 WHERE dhikrId = :dhikrId AND epochDay = :day")
    suspend fun resetDay(dhikrId: Long, day: Long)

    @Query("DELETE FROM daily_count")
    suspend fun clearAll()
}
