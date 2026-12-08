package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import javax.inject.Inject

open class GetDailyNotificationEnabledUseCase @Inject constructor(
    private val securePreferencesManager: SecurePreferencesManager
) {
    open operator fun invoke(): Boolean {
        return securePreferencesManager.isDailyNotificationEnabled()
    }
}
