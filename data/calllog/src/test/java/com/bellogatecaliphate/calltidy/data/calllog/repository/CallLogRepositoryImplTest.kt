package com.bellogatecaliphate.calltidy.data.calllog.repository

import com.bellogatecaliphate.calltidy.core.model.DeletedCallRecord
import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.data.calllog.dao.DeletedCallDao
import com.bellogatecaliphate.calltidy.data.calllog.datasource.CallLogDataSource
import com.bellogatecaliphate.calltidy.data.calllog.entity.DeletedCallEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FakeDeletedCallDao : DeletedCallDao {
    private val calls = mutableListOf<DeletedCallEntity>()
    private val flow = MutableStateFlow<List<DeletedCallEntity>>(emptyList())

    override fun getAllDeletedCalls(): Flow<List<DeletedCallEntity>> = flow

    override fun insertDeletedCall(call: DeletedCallEntity) {
        calls.add(call)
        flow.value = calls.toList()
    }

    override fun clearHistory() {
        calls.clear()
        flow.value = emptyList()
    }
}

class FakeCallLogDataSource : CallLogDataSource(context = null) {
    var recordsToReturn = listOf<DeletedCallRecord>()

    override fun cleanCallLogs(rules: List<SpamRule>): List<DeletedCallRecord> {
        return recordsToReturn
    }
}

class CallLogRepositoryImplTest {

    private lateinit var fakeDao: FakeDeletedCallDao
    private lateinit var fakeDataSource: FakeCallLogDataSource
    private lateinit var repository: CallLogRepositoryImpl

    @Before
    fun setUp() {
        fakeDao = FakeDeletedCallDao()
        fakeDataSource = FakeCallLogDataSource()
        repository = CallLogRepositoryImpl(fakeDataSource, fakeDao)
    }

    @Test
    fun performCleanup_insertsDeletedRecordsAndReturnsCount() = runBlocking {
        fakeDataSource.recordsToReturn = listOf(
            DeletedCallRecord(id = 1L, number = "+1234567890", deletedAt = 1000L, callTime = 500L)
        )

        val count = repository.performCleanup(emptyList())

        assertEquals(1, count)
        val deleted = repository.getDeletedCalls().first()
        assertEquals(1, deleted.size)
        assertEquals("+1234567890", deleted[0].number)
    }

    @Test
    fun clearHistory_removesAllRecords() = runBlocking {
        fakeDao.insertDeletedCall(DeletedCallEntity(id = 1L, number = "123", deletedAt = 100L, callTime = 50L))
        repository.clearHistory()

        val deleted = repository.getDeletedCalls().first()
        assertEquals(0, deleted.size)
    }
}
