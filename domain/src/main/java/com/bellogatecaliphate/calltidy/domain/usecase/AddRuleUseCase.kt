package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.core.model.SpamRule
import com.bellogatecaliphate.calltidy.data.rules.repository.RulesRepository
import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import javax.inject.Inject

class AddRuleUseCase @Inject constructor(
    private val rulesRepository: RulesRepository,
    private val securePreferencesManager: SecurePreferencesManager
) {
    suspend operator fun invoke(rule: SpamRule) {
        val digitsOnly = rule.number.filter { it.isDigit() }
        if (digitsOnly.isNotBlank()) {
            rulesRepository.addRule(rule.copy(number = digitsOnly))
            securePreferencesManager.ensureTrialStarted()
        }
    }
}
