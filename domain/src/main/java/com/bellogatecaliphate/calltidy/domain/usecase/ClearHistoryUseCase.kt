package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.data.calllog.repository.CallLogRepository
import javax.inject.Inject

class ClearHistoryUseCase @Inject constructor(
    private val callLogRepository: CallLogRepository
) {
    suspend operator fun invoke() {
        callLogRepository.clearHistory()
    }
}
