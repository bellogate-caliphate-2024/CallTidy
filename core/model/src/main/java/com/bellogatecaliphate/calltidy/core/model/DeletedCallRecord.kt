package com.bellogatecaliphate.calltidy.core.model

data class DeletedCallRecord(
    val id: Long = 0L,
    val number: String,
    val deletedAt: Long,
    val callTime: Long = 0L
)
