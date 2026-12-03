package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.data.rules.repository.RulesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetRulesUseCase @Inject constructor(
    private val rulesRepository: RulesRepository
) {
    operator fun invoke(): Flow<List<SpamRule>> {
        return rulesRepository.getRules()
    }
}
