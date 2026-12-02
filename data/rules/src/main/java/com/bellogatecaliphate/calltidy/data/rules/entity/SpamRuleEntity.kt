package com.bellogatecaliphate.calltidy.data.rules.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.bellogatecaliphate.calltidy.core.model.MatchType

@Entity(tableName = "spam_rules")
data class SpamRuleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val number: String,
    val matchType: MatchType
)
