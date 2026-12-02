package com.bellogatecaliphate.calltidy.data.rules.repository

import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.data.rules.dao.SpamRuleDao
import com.bellogatecaliphate.calltidy.data.rules.entity.SpamRuleEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class RulesRepositoryImpl @Inject constructor(
    private val spamRuleDao: SpamRuleDao
) : RulesRepository {

    override fun getRules(): Flow<List<SpamRule>> {
        return spamRuleDao.getAllRules().map { entities ->
            entities.map { entity ->
                SpamRule(
                    id = entity.id,
                    number = entity.number,
                    matchType = entity.matchType
                )
            }
        }
    }

    override suspend fun addRule(rule: SpamRule) {
        withContext(Dispatchers.IO) {
            spamRuleDao.insertRule(
                SpamRuleEntity(
                    id = rule.id,
                    number = rule.number,
                    matchType = rule.matchType
                )
            )
        }
    }

    override suspend fun deleteRule(ruleId: Long) {
        withContext(Dispatchers.IO) {
            spamRuleDao.deleteRule(ruleId)
        }
    }

    override suspend fun deleteAllRules() {
        withContext(Dispatchers.IO) {
            spamRuleDao.deleteAllRules()
        }
    }
}
