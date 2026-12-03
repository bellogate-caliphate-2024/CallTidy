package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.data.rules.repository.RulesRepository
import javax.inject.Inject

class DeleteAllRulesUseCase @Inject constructor(
    private val rulesRepository: RulesRepository
) {
    suspend operator fun invoke() {
        rulesRepository.deleteAllRules()
    }
}
