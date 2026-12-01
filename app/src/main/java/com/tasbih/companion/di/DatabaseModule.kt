package com.tasbih.companion.di

import android.content.Context
import androidx.room.Room
import com.tasbih.companion.core.database.DhikrDao
import com.tasbih.companion.core.database.StatsDao
import com.tasbih.companion.core.database.TasbihDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TasbihDatabase =
        Room.databaseBuilder(context, TasbihDatabase::class.java, TasbihDatabase.NAME)
            .addCallback(TasbihDatabase.SeedCallback)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideDhikrDao(db: TasbihDatabase): DhikrDao = db.dhikrDao()

    @Provides
    fun provideStatsDao(db: TasbihDatabase): StatsDao = db.statsDao()
}
