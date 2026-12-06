package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import javax.inject.Inject

class GetAutoCleanupEnabledUseCase @Inject constructor(
    private val securePreferencesManager: SecurePreferencesManager
) {
    operator fun invoke(): Boolean {
        return securePreferencesManager.isAutomaticCleanupEnabled()
    }
}
