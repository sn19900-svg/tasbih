package com.tasbih.companion.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [DhikrEntity::class, DailyCountEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TasbihDatabase : RoomDatabase() {

    abstract fun dhikrDao(): DhikrDao
    abstract fun statsDao(): StatsDao

    companion object {
        const val NAME = "tasbih.db"

        private val PRESETS = listOf(
            "سبحان الله" to 33,
            "الحمد لله" to 33,
            "الله أكبر" to 33,
            "لا إله إلا الله" to 100,
            "أستغفر الله" to 100,
            "سبحان الله وبحمده" to 100,
            "لا حول ولا قوة إلا بالله" to 100,
            "اللهم صل على محمد" to 100,
            "سبحان الله العظيم" to 100,
            "لا إله إلا الله وحده لا شريك له" to 50
        )

        val SeedCallback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                val now = System.currentTimeMillis()
                PRESETS.forEachIndexed { index, (title, target) ->
                    db.execSQL(
                        "INSERT INTO dhikr (title, target, isPreset, createdAt, sortOrder) VALUES (?, ?, 1, ?, ?)",
                        arrayOf(title, target, now + index, index + 1)
                    )
                }
            }
        }
    }
}
