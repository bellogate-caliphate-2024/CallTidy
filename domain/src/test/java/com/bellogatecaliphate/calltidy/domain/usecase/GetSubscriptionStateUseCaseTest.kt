package com.bellogatecaliphate.calltidy.domain.usecase

import android.app.Activity
import com.bellogatecaliphate.calltidy.core.model.SubscriptionState
import com.bellogatecaliphate.calltidy.domain.repository.BillingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeBillingRepo : BillingRepository {
    private val _state = MutableStateFlow(SubscriptionState(isSubscribed = false, isTrialActive = true, trialDaysRemaining = 14))
    override val subscriptionState: StateFlow<SubscriptionState> = _state.asStateFlow()
    override fun launchBillingFlow(activity: Activity) {}
    override fun restorePurchases() {}
}

class GetSubscriptionStateUseCaseTest {

    private val fakeRepo = FakeBillingRepo()
    private val useCase = GetSubscriptionStateUseCase(fakeRepo)

    @Test
    fun subscriptionState_defaultAccessGranted() = runBlocking {
        val state = useCase().first()
        assertTrue(state.hasAccess)
        assertFalse(state.isTrialExpired)
        assertEquals(14, state.trialDaysRemaining)
    }

    @Test
    fun subscriptionState_expiredTrialBlocksAccess() {
        val state = SubscriptionState(
            isSubscribed = false,
            isTrialActive = false,
            trialDaysRemaining = 0
        )
        assertTrue(state.isTrialExpired)
        assertFalse(state.hasAccess)
    }

    @Test
    fun subscriptionState_activeSubWithExpiredTrialGrantsAccess() {
        val state = SubscriptionState(
            isSubscribed = true,
            isTrialActive = false,
            trialDaysRemaining = 0
        )
        assertFalse(state.isTrialExpired)
        assertTrue(state.hasAccess)
    }
}
