package com.bellogatecaliphate.calltidy.feature.main

import android.app.Activity
import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.core.model.SubscriptionState
import com.bellogatecaliphate.calltidy.data.rules.repository.RulesRepository
import com.bellogatecaliphate.calltidy.domain.repository.BillingRepository
import com.bellogatecaliphate.calltidy.domain.usecase.GetSubscriptionStateUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.HasRulesUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.LaunchBillingFlowUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.RestorePurchasesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeRulesRepoForMain : RulesRepository {
    override fun getRules(): Flow<List<SpamRule>> = flowOf(emptyList())
    override suspend fun addRule(rule: SpamRule) {}
    override suspend fun deleteRule(ruleId: Long) {}
    override suspend fun deleteAllRules() {}
}

private class FakeBillingRepoForMain : BillingRepository {
    private val _state = MutableStateFlow(SubscriptionState(isSubscribed = false, isTrialActive = true, trialDaysRemaining = 14))
    override val subscriptionState: StateFlow<SubscriptionState> = _state.asStateFlow()
    override fun launchBillingFlow(activity: Activity) {}
    override fun restorePurchases() {}
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: MainViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val repo = FakeRulesRepoForMain()
        val billingRepo = FakeBillingRepoForMain()
        val hasRulesUseCase = HasRulesUseCase(repo)
        val getSubStateUseCase = GetSubscriptionStateUseCase(billingRepo)
        val launchBillingFlowUseCase = LaunchBillingFlowUseCase(billingRepo)
        val restorePurchasesUseCase = RestorePurchasesUseCase(billingRepo)
        viewModel = MainViewModel(
            hasRulesUseCase = hasRulesUseCase,
            getSubscriptionStateUseCase = getSubStateUseCase,
            launchBillingFlowUseCase = launchBillingFlowUseCase,
            restorePurchasesUseCase = restorePurchasesUseCase
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun subscriptionState_initializesWithAccess() = runTest {
        val state = viewModel.subscriptionState.value
        assertTrue(state.hasAccess)
        assertFalse(state.isTrialExpired)
    }
}
