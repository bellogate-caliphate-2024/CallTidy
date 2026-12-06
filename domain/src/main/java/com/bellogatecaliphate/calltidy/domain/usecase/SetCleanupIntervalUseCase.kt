package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import javax.inject.Inject

class SetCleanupIntervalUseCase @Inject constructor(
    private val securePreferencesManager: SecurePreferencesManager
) {
    operator fun invoke(minutes: Int) {
        securePreferencesManager.setCleanupIntervalMinutes(minutes)
    }
}
