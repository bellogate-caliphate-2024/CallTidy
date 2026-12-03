package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.data.rules.repository.RulesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class HasRulesUseCase @Inject constructor(
    private val rulesRepository: RulesRepository
) {
    operator fun invoke(): Flow<Boolean> {
        return rulesRepository.getRules().map { rules -> rules.isNotEmpty() }
    }
}
