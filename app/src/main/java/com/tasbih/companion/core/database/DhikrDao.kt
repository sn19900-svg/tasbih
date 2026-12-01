package com.tasbih.companion.core.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "dhikr")
data class DhikrEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val target: Int,
    val isPreset: Boolean,
    val createdAt: Long,
    val sortOrder: Int
)

@Dao
interface DhikrDao {

    @Query("SELECT * FROM dhikr ORDER BY sortOrder ASC, createdAt ASC")
    fun observeAll(): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM dhikr WHERE id = :id")
    suspend fun byId(id: Long): DhikrEntity?

    @Query("SELECT COALESCE(MAX(sortOrder), 0) FROM dhikr")
    suspend fun maxOrder(): Int

    @Query("SELECT COUNT(*) FROM dhikr")
    suspend fun count(): Int

    @Insert
    suspend fun insert(entity: DhikrEntity): Long

    @Update
    suspend fun update(entity: DhikrEntity)

    @Query("DELETE FROM dhikr WHERE id = :id")
    suspend fun deleteById(id: Long)
}
