package com.bellogatecaliphate.calltidy.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bellogatecaliphate.calltidy.core.model.SubscriptionState
import com.bellogatecaliphate.calltidy.domain.usecase.GetAutoCleanupEnabledUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetCleanupIntervalUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetDeletedCallsUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetRulesUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetSubscriptionStateUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.PerformCleanupUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.SetAutoCleanupEnabledUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.SetCleanupIntervalUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val rulesCount: Int = 0,
    val deletedCallsCount: Int = 0,
    val isAutomaticCleanupEnabled: Boolean = false,
    val cleanupIntervalMinutes: Int = 0, // 0 = Instant
    val lastCleanupText: String = "No cleanup yet",
    val isServiceRunning: Boolean = false,
    val subscriptionState: SubscriptionState = SubscriptionState()
)

private data class BaseHomeState(
    val rulesCount: Int,
    val deletedCallsCount: Int,
    val isAutomaticCleanupEnabled: Boolean,
    val cleanupIntervalMinutes: Int,
    val lastCleanupText: String
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRulesUseCase: GetRulesUseCase,
    private val getDeletedCallsUseCase: GetDeletedCallsUseCase,
    private val performCleanupUseCase: PerformCleanupUseCase,
    private val getSubscriptionStateUseCase: GetSubscriptionStateUseCase,
    private val getAutoCleanupEnabledUseCase: GetAutoCleanupEnabledUseCase,
    private val setAutoCleanupEnabledUseCase: SetAutoCleanupEnabledUseCase,
    private val getCleanupIntervalUseCase: GetCleanupIntervalUseCase,
    private val setCleanupIntervalUseCase: SetCleanupIntervalUseCase
) : ViewModel() {

    private val _isAutomaticCleanupEnabled = MutableStateFlow(getAutoCleanupEnabledUseCase())
    private val _cleanupIntervalMinutes = MutableStateFlow(getCleanupIntervalUseCase())
    private val _lastCleanupText = MutableStateFlow("No cleanup yet")

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                getRulesUseCase(),
                getDeletedCallsUseCase(),
                _isAutomaticCleanupEnabled,
                _cleanupIntervalMinutes,
                _lastCleanupText
            ) { rules, deletedCalls, autoEnabled, interval, lastText ->
                BaseHomeState(rules.size, deletedCalls.size, autoEnabled, interval, lastText)
            }.combine(getSubscriptionStateUseCase()) { base, subState ->
                HomeUiState(
                    rulesCount = base.rulesCount,
                    deletedCallsCount = base.deletedCallsCount,
                    isAutomaticCleanupEnabled = base.isAutomaticCleanupEnabled,
                    cleanupIntervalMinutes = base.cleanupIntervalMinutes,
                    lastCleanupText = base.lastCleanupText,
                    isServiceRunning = base.isAutomaticCleanupEnabled,
                    subscriptionState = subState
                )
            }.collect {
                _uiState.value = it
            }
        }
    }

    fun setAutomaticCleanupEnabled(enabled: Boolean) {
        _isAutomaticCleanupEnabled.value = enabled
        setAutoCleanupEnabledUseCase(enabled)
    }

    fun setCleanupInterval(minutes: Int) {
        _cleanupIntervalMinutes.value = minutes
        setCleanupIntervalUseCase(minutes)
    }

    fun runManualCleanup(onResult: (Int) -> Unit) {
        viewModelScope.launch {
            val rules = getRulesUseCase().first()
            val deletedCount = performCleanupUseCase(rules)
            _lastCleanupText.value = "Just now — Completed — $deletedCount matching records removed"
            onResult(deletedCount)
        }
    }
}
