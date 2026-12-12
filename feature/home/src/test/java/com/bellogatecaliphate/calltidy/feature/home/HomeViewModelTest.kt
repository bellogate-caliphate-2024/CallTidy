package com.bellogatecaliphate.calltidy.feature.home

import android.app.Activity
import com.bellogatecaliphate.calltidy.core.model.DeletedCallRecord
import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.core.model.SubscriptionState
import com.bellogatecaliphate.calltidy.data.calllog.repository.CallLogRepository
import com.bellogatecaliphate.calltidy.data.rules.repository.RulesRepository
import com.bellogatecaliphate.calltidy.domain.repository.BillingRepository
import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import com.bellogatecaliphate.calltidy.domain.usecase.GetAutoCleanupEnabledUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetCleanupIntervalUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetDailyNotificationEnabledUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetDeletedCallsUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetRulesUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetSubscriptionStateUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.PerformCleanupUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.SetAutoCleanupEnabledUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.SetCleanupIntervalUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.SetDailyNotificationEnabledUseCase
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

private class FakePreferencesManagerForHome : SecurePreferencesManager(null) {
    var autoCleanup = false
    var interval = 0
    var dailyNotif = true

    override fun isAutomaticCleanupEnabled(): Boolean = autoCleanup
    override fun setAutomaticCleanupEnabled(enabled: Boolean) { autoCleanup = enabled }
    override fun getCleanupIntervalMinutes(): Int = interval
    override fun setCleanupIntervalMinutes(minutes: Int) { interval = minutes }
    override fun isDailyNotificationEnabled(): Boolean = dailyNotif
    override fun setDailyNotificationEnabled(enabled: Boolean) { dailyNotif = enabled }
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
        val fakePrefs = FakePreferencesManagerForHome()

        val getRulesUseCase = GetRulesUseCase(rulesRepo)
        val getDeletedCallsUseCase = GetDeletedCallsUseCase(callLogRepo)
        val performCleanupUseCase = PerformCleanupUseCase(callLogRepo)
        val getSubscriptionStateUseCase = GetSubscriptionStateUseCase(billingRepo)

        val getAutoCleanupEnabledUseCase = GetAutoCleanupEnabledUseCase(fakePrefs)
        val setAutoCleanupEnabledUseCase = SetAutoCleanupEnabledUseCase(fakePrefs)
        val getCleanupIntervalUseCase = GetCleanupIntervalUseCase(fakePrefs)
        val setCleanupIntervalUseCase = SetCleanupIntervalUseCase(fakePrefs)
        val getDailyNotificationEnabledUseCase = GetDailyNotificationEnabledUseCase(fakePrefs)
        val setDailyNotificationEnabledUseCase = SetDailyNotificationEnabledUseCase(fakePrefs)

        viewModel = HomeViewModel(
            getRulesUseCase = getRulesUseCase,
            getDeletedCallsUseCase = getDeletedCallsUseCase,
            performCleanupUseCase = performCleanupUseCase,
            getSubscriptionStateUseCase = getSubscriptionStateUseCase,
            getAutoCleanupEnabledUseCase = getAutoCleanupEnabledUseCase,
            setAutoCleanupEnabledUseCase = setAutoCleanupEnabledUseCase,
            getCleanupIntervalUseCase = getCleanupIntervalUseCase,
            setCleanupIntervalUseCase = setCleanupIntervalUseCase,
            getDailyNotificationEnabledUseCase = getDailyNotificationEnabledUseCase,
            setDailyNotificationEnabledUseCase = setDailyNotificationEnabledUseCase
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
        assertEquals(0, state.cleanupIntervalMinutes)
        assertTrue(state.isDailyNotificationEnabled)
        assertTrue(state.subscriptionState.isTrialActive)
        assertEquals(14, state.subscriptionState.trialDaysRemaining)
    }

    @Test
    fun setAutomaticCleanupEnabled_updatesState() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.setAutomaticCleanupEnabled(true)
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isAutomaticCleanupEnabled)
    }

    @Test
    fun setCleanupInterval_updatesState() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.setCleanupInterval(15)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(15, viewModel.uiState.value.cleanupIntervalMinutes)
    }

    @Test
    fun setDailyNotificationEnabled_updatesState() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.setDailyNotificationEnabled(false)
        testDispatcher.scheduler.advanceUntilIdle()

        org.junit.Assert.assertFalse(viewModel.uiState.value.isDailyNotificationEnabled)
    }
}
