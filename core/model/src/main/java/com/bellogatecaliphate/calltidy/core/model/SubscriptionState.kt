package com.bellogatecaliphate.calltidy.core.model

data class SubscriptionState(
    val isSubscribed: Boolean = false,
    val isTrialActive: Boolean = true,
    val trialDaysRemaining: Int = 14,
    val formattedPrice: String = "₦300"
) {
    val isTrialExpired: Boolean
        get() = !isSubscribed && (!isTrialActive || trialDaysRemaining <= 0)

    val hasAccess: Boolean
        get() = isSubscribed || (isTrialActive && trialDaysRemaining > 0)
}
