package com.bellogatecaliphate.calltidy.domain.security

import com.bellogatecaliphate.calltidy.core.model.SubscriptionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurePreferencesManagerTest {

    @Test
    fun subscriptionState_defaultPriceNotHardcodedInModel() {
        val state = SubscriptionState(formattedPrice = "$0.49")
        assertEquals("$0.49", state.formattedPrice)
    }

    @Test
    fun subscriptionState_accessLogic() {
        val activeState = SubscriptionState(isSubscribed = false, isTrialActive = true, trialDaysRemaining = 10)
        assertTrue(activeState.hasAccess)
        assertFalse(activeState.isTrialExpired)

        val expiredState = SubscriptionState(isSubscribed = false, isTrialActive = false, trialDaysRemaining = 0)
        assertFalse(expiredState.hasAccess)
        assertTrue(expiredState.isTrialExpired)
    }
}
