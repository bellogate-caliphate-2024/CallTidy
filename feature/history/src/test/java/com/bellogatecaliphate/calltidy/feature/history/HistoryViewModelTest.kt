package com.bellogatecaliphate.calltidy.feature.history

import com.bellogatecaliphate.calltidy.core.model.DeletedCallRecord
import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.data.calllog.repository.CallLogRepository
import com.bellogatecaliphate.calltidy.domain.usecase.ClearHistoryUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetDeletedCallsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeCallLogRepositoryForHistory : CallLogRepository {
    private val records = mutableListOf<DeletedCallRecord>()
    private val flow = MutableStateFlow<List<DeletedCallRecord>>(emptyList())

    fun addRecord(record: DeletedCallRecord) {
        records.add(record)
        flow.value = records.toList()
    }

    override fun getDeletedCalls(): Flow<List<DeletedCallRecord>> = flow

    override suspend fun performCleanup(rules: List<SpamRule>): Int = 0

    override suspend fun clearHistory() {
        records.clear()
        flow.value = emptyList()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepo: FakeCallLogRepositoryForHistory
    private lateinit var viewModel: HistoryViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepo = FakeCallLogRepositoryForHistory()
        val getDeletedCallsUseCase = GetDeletedCallsUseCase(fakeRepo)
        val clearHistoryUseCase = ClearHistoryUseCase(fakeRepo)

        viewModel = HistoryViewModel(
            getDeletedCallsUseCase = getDeletedCallsUseCase,
            clearHistoryUseCase = clearHistoryUseCase,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun deletedCalls_initializesEmpty() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.deletedCalls.value.isEmpty())
    }

    @Test
    fun deletedCalls_emitsRecordsWhenAdded() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        fakeRepo.addRecord(DeletedCallRecord(id = 1L, number = "+123456789", deletedAt = 1000L))
        testDispatcher.scheduler.advanceUntilIdle()

        val list = viewModel.deletedCalls.value
        assertEquals(1, list.size)
        assertEquals("+123456789", list[0].number)
    }

    @Test
    fun clearHistory_clearsRecordsFromViewModelState() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        fakeRepo.addRecord(DeletedCallRecord(id = 1L, number = "+123456789", deletedAt = 1000L))
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.clearHistory()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.deletedCalls.value.isEmpty())
    }
}
