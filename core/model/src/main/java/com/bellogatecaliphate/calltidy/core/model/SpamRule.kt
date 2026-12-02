package com.bellogatecaliphate.calltidy.core.model

data class SpamRule(
    val id: Long = 0L,
    val number: String,
    val matchType: MatchType
)
