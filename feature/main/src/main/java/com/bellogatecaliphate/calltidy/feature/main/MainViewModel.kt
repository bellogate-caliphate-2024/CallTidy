package com.bellogatecaliphate.calltidy.feature.main

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bellogatecaliphate.calltidy.core.model.SubscriptionState
import com.bellogatecaliphate.calltidy.domain.usecase.GetSubscriptionStateUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.HasRulesUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.LaunchBillingFlowUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.RestorePurchasesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    hasRulesUseCase: HasRulesUseCase,
    getSubscriptionStateUseCase: GetSubscriptionStateUseCase,
    private val launchBillingFlowUseCase: LaunchBillingFlowUseCase,
    private val restorePurchasesUseCase: RestorePurchasesUseCase
) : ViewModel() {

    val hasRules: StateFlow<Boolean> = hasRulesUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val subscriptionState: StateFlow<SubscriptionState> = getSubscriptionStateUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SubscriptionState()
        )

    fun launchBillingFlow(activity: Activity) {
        launchBillingFlowUseCase(activity)
    }

    fun restorePurchases() {
        restorePurchasesUseCase()
    }
}
