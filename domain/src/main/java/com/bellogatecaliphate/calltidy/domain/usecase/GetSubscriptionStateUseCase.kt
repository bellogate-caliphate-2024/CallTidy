package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.core.model.SubscriptionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class GetSubscriptionStateUseCase @Inject constructor() {
    operator fun invoke(): Flow<SubscriptionState> {
        return flowOf(
            SubscriptionState(
                isSubscribed = false,
                isTrialActive = true,
                trialDaysRemaining = 14
            )
        )
    }
}
