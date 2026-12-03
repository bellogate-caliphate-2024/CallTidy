package com.bellogatecaliphate.calltidy.feature.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bellogatecaliphate.calltidy.core.model.SubscriptionState
import com.bellogatecaliphate.calltidy.domain.usecase.GetSubscriptionStateUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.HasRulesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    hasRulesUseCase: HasRulesUseCase,
    getSubscriptionStateUseCase: GetSubscriptionStateUseCase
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
}
