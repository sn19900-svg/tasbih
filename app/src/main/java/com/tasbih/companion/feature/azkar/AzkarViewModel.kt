package com.tasbih.companion.feature.azkar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tasbih.companion.domain.model.Dhikr
import com.tasbih.companion.domain.model.DhikrProgress
import com.tasbih.companion.domain.usecase.AddCustomDhikrUseCase
import com.tasbih.companion.domain.usecase.DeleteDhikrUseCase
import com.tasbih.companion.domain.usecase.ObserveAzkarListUseCase
import com.tasbih.companion.domain.usecase.SelectDhikrUseCase
import com.tasbih.companion.domain.usecase.UpdateDhikrUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AzkarUiState(
    val items: List<DhikrProgress> = emptyList()
)

@HiltViewModel
class AzkarViewModel @Inject constructor(
    observeAzkarList: ObserveAzkarListUseCase,
    private val addDhikr: AddCustomDhikrUseCase,
    private val updateDhikr: UpdateDhikrUseCase,
    private val deleteDhikr: DeleteDhikrUseCase,
    private val selectDhikr: SelectDhikrUseCase
) : ViewModel() {

    val uiState: StateFlow<AzkarUiState> =
        observeAzkarList().map { AzkarUiState(items = it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AzkarUiState())

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun save(id: Long?, title: String, targetText: String) {
        val target = targetText.toIntOrNull() ?: 0
        viewModelScope.launch {
            val result = if (id == null) addDhikr(title, target) else updateDhikr(id, title, target)
            result.onSuccess {
                _messages.tryEmit(if (id == null) "تمت إضافة الذكر" else "تم تحديث الذكر")
            }.onFailure {
                _messages.tryEmit(it.message ?: "تعذّر الحفظ")
            }
        }
    }

    fun delete(id: Long) {
        viewModelScope.launch {
            deleteDhikr(id)
            _messages.tryEmit("تم حذف الذكر")
        }
    }

    fun useInCounter(dhikr: Dhikr) {
        viewModelScope.launch { selectDhikr(dhikr.id) }
    }
}
