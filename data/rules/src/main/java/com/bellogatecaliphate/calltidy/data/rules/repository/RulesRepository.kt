package com.bellogatecaliphate.calltidy.data.rules.repository

import com.bellogatecaliphate.calltidy.core.model.SpamRule
import kotlinx.coroutines.flow.Flow

interface RulesRepository {
    fun getRules(): Flow<List<SpamRule>>
    suspend fun addRule(rule: SpamRule)
    suspend fun deleteRule(ruleId: Long)
    suspend fun deleteAllRules()
}
