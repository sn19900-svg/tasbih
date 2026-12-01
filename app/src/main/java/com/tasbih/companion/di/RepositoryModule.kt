package com.tasbih.companion.di

import com.tasbih.companion.data.repository.SettingsRepositoryImpl
import com.tasbih.companion.data.repository.TasbihRepositoryImpl
import com.tasbih.companion.domain.repository.SettingsRepository
import com.tasbih.companion.domain.repository.TasbihRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTasbihRepository(impl: TasbihRepositoryImpl): TasbihRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
