package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.core.model.SubscriptionState
import com.bellogatecaliphate.calltidy.domain.repository.BillingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSubscriptionStateUseCase @Inject constructor(
    private val billingRepository: BillingRepository
) {
    operator fun invoke(): Flow<SubscriptionState> {
        return billingRepository.subscriptionState
    }
}
