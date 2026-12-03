package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.data.calllog.repository.CallLogRepository
import javax.inject.Inject

class PerformCleanupUseCase @Inject constructor(
    private val callLogRepository: CallLogRepository
) {
    suspend operator fun invoke(rules: List<SpamRule>): Int {
        return callLogRepository.performCleanup(rules)
    }
}
