package com.bellogatecaliphate.calltidy.data.rules.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.bellogatecaliphate.calltidy.data.rules.dao.SpamRuleDao
import com.bellogatecaliphate.calltidy.data.rules.entity.SpamRuleEntity

@Database(entities = [SpamRuleEntity::class], version = 1, exportSchema = false)
abstract class RulesDatabase : RoomDatabase() {
    abstract fun spamRuleDao(): SpamRuleDao

    companion object {
        const val DATABASE_NAME = "calltidy_rules.db"
    }
}
