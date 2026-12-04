package com.bellogatecaliphate.calltidy.domain.usecase

import android.app.Activity
import com.bellogatecaliphate.calltidy.domain.repository.BillingRepository
import javax.inject.Inject

class LaunchBillingFlowUseCase @Inject constructor(
    private val billingRepository: BillingRepository
) {
    operator fun invoke(activity: Activity) {
        billingRepository.launchBillingFlow(activity)
    }
}
