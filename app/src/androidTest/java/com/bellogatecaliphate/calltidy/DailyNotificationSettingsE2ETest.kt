package com.bellogatecaliphate.calltidy

import android.Manifest
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import com.bellogatecaliphate.calltidy.robot.HomeRobot
import com.bellogatecaliphate.calltidy.robot.NavigationRobot
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-End UiAutomator Test verifying Daily Notification toggle settings and preference persistence.
 */
@RunWith(AndroidJUnit4::class)
class DailyNotificationSettingsE2ETest {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.WRITE_CALL_LOG,
        Manifest.permission.POST_NOTIFICATIONS,
    )

    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    @Before
    fun setUp() {
        device.pressHome()
        NavigationRobot.launchApp(device)
    }

    @After
    fun tearDown() {
        device.pressHome()
    }

    @Test
    fun testDailyNotificationToggleInSettings() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)

        HomeRobot()
            .verifyHomeScreenLoaded()
            .openSettingsScreen()

        // 1. Scroll until Daily Activity Summary card is in view
        val cardObj = HomeRobot().findOrScrollToFind(By.textContains("Daily Activity Summary"))
        assertNotNull("Daily Activity Summary card should be present in Settings", cardObj)

        val initialNotifEnabled = prefs.isDailyNotificationEnabled()

        // 2. Click switch / card element
        val switchObj = device.findObject(By.clazz("android.widget.Switch"))
            ?: device.findObject(By.checkable(true))
            ?: cardObj

        switchObj?.click()
        Thread.sleep(1000)

        // Verify state toggled
        assertFalse("Daily notification preference should change when toggled", prefs.isDailyNotificationEnabled() == initialNotifEnabled)

        // 3. Click again to restore
        val switchObj2 = device.findObject(By.clazz("android.widget.Switch"))
            ?: device.findObject(By.checkable(true))
            ?: cardObj

        switchObj2?.click()
        Thread.sleep(1000)

        // Verify state restored
        assertTrue("Daily notification preference should restore original state", prefs.isDailyNotificationEnabled() == initialNotifEnabled)
    }
}
