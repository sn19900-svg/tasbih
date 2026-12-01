package com.tasbih.companion.domain.usecase

import com.tasbih.companion.domain.model.AppSettings
import com.tasbih.companion.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSettingsUseCase @Inject constructor(private val repo: SettingsRepository) {
    operator fun invoke(): Flow<AppSettings> = repo.settings
}

class UpdateSettingsUseCase @Inject constructor(private val repo: SettingsRepository) {
    suspend fun setVibration(enabled: Boolean) = repo.setVibration(enabled)
    suspend fun setDailyGoal(goal: Int) = repo.setDailyGoal(goal.coerceIn(1, 100000))
}
cat << 'EOF' > app/src/main/java/com/tasbih/companion/domain/usecase/SettingsUseCases.kt
package com.tasbih.companion.domain.usecase

import com.tasbih.companion.domain.model.AppSettings
import com.tasbih.companion.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSettingsUseCase @Inject constructor(private val repo: SettingsRepository) {
    operator fun invoke(): Flow<AppSettings> = repo.settings
}

class UpdateSettingsUseCase @Inject constructor(private val repo: SettingsRepository) {
    suspend fun setVibration(enabled: Boolean) = repo.setVibration(enabled)
    suspend fun setDailyGoal(goal: Int) = repo.setDailyGoal(goal.coerceIn(1, 100000))
}

cat << 'EOF' > app/src/main/java/com/tasbih/companion/domain/usecase/SettingsUseCases.kt
package com.tasbih.companion.domain.usecase

import com.tasbih.companion.domain.model.AppSettings
import com.tasbih.companion.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSettingsUseCase @Inject constructor(private val repo: SettingsRepository) {
    operator fun invoke(): Flow<AppSettings> = repo.settings
}

class UpdateSettingsUseCase @Inject constructor(private val repo: SettingsRepository) {
    suspend fun setVibration(enabled: Boolean) = repo.setVibration(enabled)
    suspend fun setDailyGoal(goal: Int) = repo.setDailyGoal(goal.coerceIn(1, 100000))
}
cat << 'EOF' > app/src/main/java/com/tasbih/companion/domain/usecase/SettingsUseCases.kt
package com.tasbih.companion.domain.usecase

import com.tasbih.companion.domain.model.AppSettings
import com.tasbih.companion.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSettingsUseCase @Inject constructor(private val repo: SettingsRepository) {
    operator fun invoke(): Flow<AppSettings> = repo.settings
}

class UpdateSettingsUseCase @Inject constructor(private val repo: SettingsRepository) {
    suspend fun setVibration(enabled: Boolean) = repo.setVibration(enabled)
    suspend fun setDailyGoal(goal: Int) = repo.setDailyGoal(goal.coerceIn(1, 100000))
}
