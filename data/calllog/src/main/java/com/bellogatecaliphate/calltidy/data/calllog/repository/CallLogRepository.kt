package com.bellogatecaliphate.calltidy.data.calllog.repository

import com.bellogatecaliphate.calltidy.core.model.DeletedCallRecord
import com.bellogatecaliphate.calltidy.core.model.SpamRule
import kotlinx.coroutines.flow.Flow

interface CallLogRepository {
    fun getDeletedCalls(): Flow<List<DeletedCallRecord>>
    suspend fun performCleanup(rules: List<SpamRule>): Int
    suspend fun clearHistory()
}
