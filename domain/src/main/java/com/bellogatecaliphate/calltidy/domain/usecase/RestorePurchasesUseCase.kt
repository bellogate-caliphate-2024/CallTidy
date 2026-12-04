package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.domain.repository.BillingRepository
import javax.inject.Inject

class RestorePurchasesUseCase @Inject constructor(
    private val billingRepository: BillingRepository
) {
    operator fun invoke() {
        billingRepository.restorePurchases()
    }
}
