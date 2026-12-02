package com.bellogatecaliphate.calltidy.data.rules.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bellogatecaliphate.calltidy.data.rules.entity.SpamRuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SpamRuleDao {
    @Query("SELECT * FROM spam_rules")
    fun getAllRules(): Flow<List<SpamRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertRule(rule: SpamRuleEntity)

    @Query("DELETE FROM spam_rules WHERE id = :ruleId")
    fun deleteRule(ruleId: Long)

    @Query("DELETE FROM spam_rules")
    fun deleteAllRules()
}
