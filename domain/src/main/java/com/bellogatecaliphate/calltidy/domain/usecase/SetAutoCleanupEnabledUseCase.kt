package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import javax.inject.Inject

class SetAutoCleanupEnabledUseCase @Inject constructor(
    private val securePreferencesManager: SecurePreferencesManager
) {
    operator fun invoke(enabled: Boolean) {
        securePreferencesManager.setAutomaticCleanupEnabled(enabled)
    }
}
