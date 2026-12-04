package com.bellogatecaliphate.calltidy.feature.home

import android.app.Activity
import com.bellogatecaliphate.calltidy.core.model.DeletedCallRecord
import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.core.model.SubscriptionState
import com.bellogatecaliphate.calltidy.data.calllog.repository.CallLogRepository
import com.bellogatecaliphate.calltidy.data.rules.repository.RulesRepository
import com.bellogatecaliphate.calltidy.domain.repository.BillingRepository
import com.bellogatecaliphate.calltidy.domain.usecase.GetDeletedCallsUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetRulesUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetSubscriptionStateUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.PerformCleanupUseCase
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeRulesRepoForHome : RulesRepository {
    override fun getRules(): Flow<List<SpamRule>> = flowOf(emptyList())
    override suspend fun addRule(rule: SpamRule) {}
    override suspend fun deleteRule(ruleId: Long) {}
    override suspend fun deleteAllRules() {}
}

private class FakeCallLogRepoForHome : CallLogRepository {
    override fun getDeletedCalls(): Flow<List<DeletedCallRecord>> = flowOf(emptyList())
    override suspend fun performCleanup(rules: List<SpamRule>): Int = 0
    override suspend fun clearHistory() {}
}

private class FakeBillingRepoForHome : BillingRepository {
    private val _state = MutableStateFlow(SubscriptionState(isSubscribed = false, isTrialActive = true, trialDaysRemaining = 14))
    override val subscriptionState: StateFlow<SubscriptionState> = _state.asStateFlow()
    override fun launchBillingFlow(activity: Activity) {}
    override fun restorePurchases() {}
}

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val rulesRepo = FakeRulesRepoForHome()
        val callLogRepo = FakeCallLogRepoForHome()
        val billingRepo = FakeBillingRepoForHome()

        val getRulesUseCase = GetRulesUseCase(rulesRepo)
        val getDeletedCallsUseCase = GetDeletedCallsUseCase(callLogRepo)
        val performCleanupUseCase = PerformCleanupUseCase(callLogRepo)
        val getSubscriptionStateUseCase = GetSubscriptionStateUseCase(billingRepo)

        viewModel = HomeViewModel(
            getRulesUseCase = getRulesUseCase,
            getDeletedCallsUseCase = getDeletedCallsUseCase,
            performCleanupUseCase = performCleanupUseCase,
            getSubscriptionStateUseCase = getSubscriptionStateUseCase
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun uiState_initializesWithSubscriptionStateAndDefaults() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.value

        assertEquals(0, state.rulesCount)
        assertEquals(5, state.cleanupIntervalMinutes)
        assertTrue(state.subscriptionState.isTrialActive)
        assertEquals(14, state.subscriptionState.trialDaysRemaining)
    }
}
