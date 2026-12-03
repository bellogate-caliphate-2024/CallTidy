package com.bellogatecaliphate.calltidy.feature.main

import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.data.rules.repository.RulesRepository
import com.bellogatecaliphate.calltidy.domain.usecase.GetSubscriptionStateUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.HasRulesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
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

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: MainViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val repo = FakeRulesRepoForMain()
        val hasRulesUseCase = HasRulesUseCase(repo)
        val getSubStateUseCase = GetSubscriptionStateUseCase()
        viewModel = MainViewModel(hasRulesUseCase, getSubStateUseCase)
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
