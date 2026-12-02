package com.bellogatecaliphate.calltidy.data.rules.repository

import com.bellogatecaliphate.calltidy.core.model.MatchType
import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.data.rules.dao.SpamRuleDao
import com.bellogatecaliphate.calltidy.data.rules.entity.SpamRuleEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FakeSpamRuleDao : SpamRuleDao {
    private val rules = mutableListOf<SpamRuleEntity>()
    private val flow = MutableStateFlow<List<SpamRuleEntity>>(emptyList())

    override fun getAllRules(): Flow<List<SpamRuleEntity>> = flow

    override fun insertRule(rule: SpamRuleEntity) {
        rules.removeAll { it.id == rule.id }
        rules.add(rule)
        flow.value = rules.toList()
    }

    override fun deleteRule(ruleId: Long) {
        rules.removeAll { it.id == ruleId }
        flow.value = rules.toList()
    }

    override fun deleteAllRules() {
        rules.clear()
        flow.value = emptyList()
    }
}

class RulesRepositoryImplTest {

    private lateinit var fakeDao: FakeSpamRuleDao
    private lateinit var repository: RulesRepositoryImpl

    @Before
    fun setUp() {
        fakeDao = FakeSpamRuleDao()
        repository = RulesRepositoryImpl(fakeDao)
    }

    @Test
    fun addRule_insertsRuleSuccessfully() = runBlocking {
        val rule = SpamRule(id = 1L, number = "123456", matchType = MatchType.EXACT)
        repository.addRule(rule)

        val rules = repository.getRules().first()
        assertEquals(1, rules.size)
        assertEquals("123456", rules[0].number)
    }

    @Test
    fun deleteRule_removesRuleSuccessfully() = runBlocking {
        val rule = SpamRule(id = 1L, number = "123456", matchType = MatchType.EXACT)
        repository.addRule(rule)
        repository.deleteRule(1L)

        val rules = repository.getRules().first()
        assertEquals(0, rules.size)
    }

    @Test
    fun deleteAllRules_clearsAllRules() = runBlocking {
        repository.addRule(SpamRule(id = 1L, number = "123", matchType = MatchType.EXACT))
        repository.addRule(SpamRule(id = 2L, number = "456", matchType = MatchType.EXACT))
        repository.deleteAllRules()

        val rules = repository.getRules().first()
        assertEquals(0, rules.size)
    }
}
