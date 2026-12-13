package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.core.model.MatchType
import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.data.rules.repository.RulesRepository
import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeRulesRepository : RulesRepository {
    private val rulesList = mutableListOf<SpamRule>()
    private val flow = MutableStateFlow<List<SpamRule>>(emptyList())

    override fun getRules(): Flow<List<SpamRule>> = flow

    override suspend fun addRule(rule: SpamRule) {
        rulesList.removeAll { it.id == rule.id }
        rulesList.add(rule)
        flow.value = rulesList.toList()
    }

    override suspend fun deleteRule(ruleId: Long) {
        rulesList.removeAll { it.id == ruleId }
        flow.value = rulesList.toList()
    }

    override suspend fun deleteAllRules() {
        rulesList.clear()
        flow.value = emptyList()
    }
}

private class FakePrefsManagerForRules : SecurePreferencesManager(null) {
    var trialStarted = false
    override fun ensureTrialStarted(): Long {
        trialStarted = true
        return System.currentTimeMillis()
    }
}

class RulesUseCasesTest {

    private lateinit var fakeRepository: FakeRulesRepository
    private lateinit var fakePrefs: FakePrefsManagerForRules
    private lateinit var getRulesUseCase: GetRulesUseCase
    private lateinit var hasRulesUseCase: HasRulesUseCase
    private lateinit var addRuleUseCase: AddRuleUseCase
    private lateinit var deleteRuleUseCase: DeleteRuleUseCase
    private lateinit var deleteAllRulesUseCase: DeleteAllRulesUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeRulesRepository()
        fakePrefs = FakePrefsManagerForRules()
        getRulesUseCase = GetRulesUseCase(fakeRepository)
        hasRulesUseCase = HasRulesUseCase(fakeRepository)
        addRuleUseCase = AddRuleUseCase(fakeRepository, fakePrefs)
        deleteRuleUseCase = DeleteRuleUseCase(fakeRepository)
        deleteAllRulesUseCase = DeleteAllRulesUseCase(fakeRepository)
    }

    @Test
    fun hasRulesUseCase_returnsFalseWhenEmpty_andTrueWhenNotEmpty() = runBlocking {
        assertFalse(hasRulesUseCase().first())

        addRuleUseCase(SpamRule(id = 1L, number = "12345", matchType = MatchType.EXACT))

        assertTrue(hasRulesUseCase().first())
        assertTrue(fakePrefs.trialStarted)
    }

    @Test
    fun addRuleUseCase_trimsNumberAndInserts() = runBlocking {
        addRuleUseCase(SpamRule(id = 1L, number = "  080123  ", matchType = MatchType.EXACT))

        val rules = getRulesUseCase().first()
        assertEquals(1, rules.size)
        assertEquals("080123", rules[0].number)
        assertTrue(fakePrefs.trialStarted)
    }

    @Test
    fun addRuleUseCase_filtersOutNonDigitCharacters() = runBlocking {
        addRuleUseCase(SpamRule(id = 1L, number = "+1 (800) 555-abc!", matchType = MatchType.EXACT))

        val rules = getRulesUseCase().first()
        assertEquals(1, rules.size)
        assertEquals("1800555", rules[0].number)
    }

    @Test
    fun addRuleUseCase_ignoresBlankNumber() = runBlocking {
        addRuleUseCase(SpamRule(id = 1L, number = "  abc! ", matchType = MatchType.EXACT))

        val rules = getRulesUseCase().first()
        assertEquals(0, rules.size)
    }

    @Test
    fun deleteRuleUseCase_removesRule() = runBlocking {
        addRuleUseCase(SpamRule(id = 10L, number = "999", matchType = MatchType.EXACT))
        deleteRuleUseCase(10L)

        val rules = getRulesUseCase().first()
        assertEquals(0, rules.size)
    }

    @Test
    fun deleteAllRulesUseCase_clearsAllRules() = runBlocking {
        addRuleUseCase(SpamRule(id = 1L, number = "111", matchType = MatchType.EXACT))
        addRuleUseCase(SpamRule(id = 2L, number = "222", matchType = MatchType.EXACT))
        deleteAllRulesUseCase()

        val rules = getRulesUseCase().first()
        assertEquals(0, rules.size)
    }
}
