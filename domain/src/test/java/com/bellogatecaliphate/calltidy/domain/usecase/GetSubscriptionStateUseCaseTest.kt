package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.core.model.SubscriptionState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GetSubscriptionStateUseCaseTest {

    private val useCase = GetSubscriptionStateUseCase()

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
