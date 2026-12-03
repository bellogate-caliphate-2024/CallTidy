package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.core.model.DeletedCallRecord
import com.bellogatecaliphate.calltidy.core.model.MatchType
import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.data.calllog.repository.CallLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FakeCallLogRepository : CallLogRepository {
    private val deletedList = mutableListOf<DeletedCallRecord>()
    private val flow = MutableStateFlow<List<DeletedCallRecord>>(emptyList())

    override fun getDeletedCalls(): Flow<List<DeletedCallRecord>> = flow

    override suspend fun performCleanup(rules: List<SpamRule>): Int {
        val count = rules.size
        for (i in 1..count) {
            val record = DeletedCallRecord(id = i.toLong(), number = "123", deletedAt = 1000L, callTime = 500L)
            deletedList.add(record)
        }
        flow.value = deletedList.toList()
        return count
    }

    override suspend fun clearHistory() {
        deletedList.clear()
        flow.value = emptyList()
    }
}

class CallLogUseCasesTest {

    private lateinit var fakeRepository: FakeCallLogRepository
    private lateinit var getDeletedCallsUseCase: GetDeletedCallsUseCase
    private lateinit var performCleanupUseCase: PerformCleanupUseCase
    private lateinit var clearHistoryUseCase: ClearHistoryUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeCallLogRepository()
        getDeletedCallsUseCase = GetDeletedCallsUseCase(fakeRepository)
        performCleanupUseCase = PerformCleanupUseCase(fakeRepository)
        clearHistoryUseCase = ClearHistoryUseCase(fakeRepository)
    }

    @Test
    fun performCleanupUseCase_returnsDeletedCount_andUpdatesHistory() = runBlocking {
        val rules = listOf(SpamRule(id = 1L, number = "123", matchType = MatchType.EXACT))
        val count = performCleanupUseCase(rules)

        assertEquals(1, count)
        val history = getDeletedCallsUseCase().first()
        assertEquals(1, history.size)
    }

    @Test
    fun clearHistoryUseCase_removesAllHistory() = runBlocking {
        performCleanupUseCase(listOf(SpamRule(id = 1L, number = "123", matchType = MatchType.EXACT)))
        clearHistoryUseCase()

        val history = getDeletedCallsUseCase().first()
        assertEquals(0, history.size)
    }
}
