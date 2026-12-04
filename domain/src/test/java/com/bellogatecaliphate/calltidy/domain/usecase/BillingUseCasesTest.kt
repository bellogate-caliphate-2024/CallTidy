package com.bellogatecaliphate.calltidy.domain.usecase

import android.app.Activity
import com.bellogatecaliphate.calltidy.core.model.SubscriptionState
import com.bellogatecaliphate.calltidy.domain.repository.BillingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeBillingRepositoryForUseCases : BillingRepository {
    private val _state = MutableStateFlow(SubscriptionState())
    override val subscriptionState: StateFlow<SubscriptionState> = _state.asStateFlow()
    var launchCalled = false
    var restoreCalled = false

    override fun launchBillingFlow(activity: Activity) {
        launchCalled = true
    }

    override fun restorePurchases() {
        restoreCalled = true
    }
}

class BillingUseCasesTest {

    @Test
    fun launchBillingFlowUseCase_triggersRepository() {
        val fakeRepo = FakeBillingRepositoryForUseCases()
        val useCase = LaunchBillingFlowUseCase(fakeRepo)

        useCase(Activity())
        assertTrue(fakeRepo.launchCalled)
    }

    @Test
    fun restorePurchasesUseCase_triggersRepository() {
        val fakeRepo = FakeBillingRepositoryForUseCases()
        val useCase = RestorePurchasesUseCase(fakeRepo)

        useCase()
        assertTrue(fakeRepo.restoreCalled)
    }
}
