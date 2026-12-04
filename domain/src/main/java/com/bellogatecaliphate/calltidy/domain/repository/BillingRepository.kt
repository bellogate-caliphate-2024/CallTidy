package com.bellogatecaliphate.calltidy.domain.repository

import android.app.Activity
import com.bellogatecaliphate.calltidy.core.model.SubscriptionState
import kotlinx.coroutines.flow.StateFlow

interface BillingRepository {
    val subscriptionState: StateFlow<SubscriptionState>
    fun launchBillingFlow(activity: Activity)
    fun restorePurchases()
}
