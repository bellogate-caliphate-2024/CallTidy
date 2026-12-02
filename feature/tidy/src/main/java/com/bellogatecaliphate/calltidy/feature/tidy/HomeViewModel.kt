package com.bellogatecaliphate.calltidy.feature.tidy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bellogatecaliphate.calltidy.data.calllog.repository.CallLogRepository
import com.bellogatecaliphate.calltidy.data.rules.repository.RulesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val rulesCount: Int = 0,
    val deletedCallsCount: Int = 0,
    val isAutomaticCleanupEnabled: Boolean = false,
    val cleanupIntervalMinutes: Int = 30,
    val lastCleanupText: String = "No cleanup yet",
    val isServiceRunning: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val rulesRepository: RulesRepository,
    private val callLogRepository: CallLogRepository
) : ViewModel() {

    private val _isAutomaticCleanupEnabled = MutableStateFlow(false)
    private val _cleanupIntervalMinutes = MutableStateFlow(30)
    private val _lastCleanupText = MutableStateFlow("No cleanup yet")

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                rulesRepository.getRules(),
                callLogRepository.getDeletedCalls(),
                _isAutomaticCleanupEnabled,
                _cleanupIntervalMinutes,
                _lastCleanupText
            ) { rules, deletedCalls, autoEnabled, interval, lastText ->
                HomeUiState(
                    rulesCount = rules.size,
                    deletedCallsCount = deletedCalls.size,
                    isAutomaticCleanupEnabled = autoEnabled,
                    cleanupIntervalMinutes = interval,
                    lastCleanupText = lastText,
                    isServiceRunning = autoEnabled
                )
            }.collect {
                _uiState.value = it
            }
        }
    }

    fun setAutomaticCleanupEnabled(enabled: Boolean) {
        _isAutomaticCleanupEnabled.value = enabled
    }

    fun setCleanupInterval(minutes: Int) {
        _cleanupIntervalMinutes.value = minutes
    }

    fun runManualCleanup(onResult: (Int) -> Unit) {
        viewModelScope.launch {
            val rules = rulesRepository.getRules().first()
            val deletedCount = callLogRepository.performCleanup(rules)
            _lastCleanupText.value = "Just now — Completed — $deletedCount matching records removed"
            onResult(deletedCount)
        }
    }
}
