package com.bellogatecaliphate.calltidy.domain.usecase

import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakePreferencesManager : SecurePreferencesManager(unsafeNullContext()) {
    private var dailyNotifEnabled = true

    override fun isDailyNotificationEnabled(): Boolean = dailyNotifEnabled

    override fun setDailyNotificationEnabled(enabled: Boolean) {
        dailyNotifEnabled = enabled
    }
}

@Suppress("UNCHECKED_CAST")
private fun <T> unsafeNullContext(): T = null as T

class DailyNotificationUseCasesTest {

    private lateinit var fakePrefs: FakePreferencesManager
    private lateinit var getDailyNotificationEnabledUseCase: GetDailyNotificationEnabledUseCase
    private lateinit var setDailyNotificationEnabledUseCase: SetDailyNotificationEnabledUseCase

    @Before
    fun setUp() {
        fakePrefs = FakePreferencesManager()
        getDailyNotificationEnabledUseCase = GetDailyNotificationEnabledUseCase(fakePrefs)
        setDailyNotificationEnabledUseCase = SetDailyNotificationEnabledUseCase(fakePrefs)
    }

    @Test
    fun getDailyNotificationEnabledUseCase_returnsPreferenceValue() {
        assertTrue(getDailyNotificationEnabledUseCase())

        fakePrefs.setDailyNotificationEnabled(false)
        assertFalse(getDailyNotificationEnabledUseCase())
    }

    @Test
    fun setDailyNotificationEnabledUseCase_updatesPreferenceValue() {
        setDailyNotificationEnabledUseCase(false)
        assertFalse(getDailyNotificationEnabledUseCase())

        setDailyNotificationEnabledUseCase(true)
        assertTrue(getDailyNotificationEnabledUseCase())
    }
}
