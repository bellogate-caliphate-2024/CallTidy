package com.bellogatecaliphate.calltidy.data.calllog.repository

import com.bellogatecaliphate.calltidy.core.model.DeletedCallRecord
import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.data.calllog.dao.DeletedCallDao
import com.bellogatecaliphate.calltidy.data.calllog.datasource.CallLogDataSource
import com.bellogatecaliphate.calltidy.data.calllog.entity.DeletedCallEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CallLogRepositoryImpl @Inject constructor(
    private val callLogDataSource: CallLogDataSource,
    private val deletedCallDao: DeletedCallDao
) : CallLogRepository {

    override fun getDeletedCalls(): Flow<List<DeletedCallRecord>> {
        return deletedCallDao.getAllDeletedCalls().map { entities ->
            entities.map { entity ->
                DeletedCallRecord(
                    id = entity.id,
                    number = entity.number,
                    deletedAt = entity.deletedAt,
                    callTime = entity.callTime
                )
            }
        }
    }

    override suspend fun performCleanup(rules: List<SpamRule>): Int = withContext(Dispatchers.IO) {
        val deletedRecords = callLogDataSource.cleanCallLogs(rules)
        for (record in deletedRecords) {
            deletedCallDao.insertDeletedCall(
                DeletedCallEntity(
                    number = record.number,
                    deletedAt = record.deletedAt,
                    callTime = record.callTime
                )
            )
        }
        deletedRecords.size
    }

    override suspend fun clearHistory() {
        withContext(Dispatchers.IO) {
            deletedCallDao.clearHistory()
        }
    }
}
