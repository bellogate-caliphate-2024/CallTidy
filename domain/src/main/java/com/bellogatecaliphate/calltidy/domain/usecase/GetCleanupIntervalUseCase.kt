package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import javax.inject.Inject

class GetCleanupIntervalUseCase @Inject constructor(
    private val securePreferencesManager: SecurePreferencesManager
) {
    operator fun invoke(): Int {
        return securePreferencesManager.getCleanupIntervalMinutes()
    }
}
