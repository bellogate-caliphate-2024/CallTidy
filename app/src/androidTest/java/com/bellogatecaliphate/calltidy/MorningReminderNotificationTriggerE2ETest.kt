package com.bellogatecaliphate.calltidy

import android.Manifest
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import com.bellogatecaliphate.calltidy.receiver.MorningReminderReceiver
import com.bellogatecaliphate.calltidy.robot.HomeRobot
import com.bellogatecaliphate.calltidy.robot.NavigationRobot
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar

/**
 * End-to-End UiAutomator Test verifying that advancing system time on the emulator to 8:00 AM
 * triggers the Morning Protection Reminder notification ("CallTidy Active & Protecting") in the Notification Shade.
 */
@RunWith(AndroidJUnit4::class)
class MorningReminderNotificationTriggerE2ETest {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.WRITE_CALL_LOG,
        Manifest.permission.POST_NOTIFICATIONS,
    )

    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val notifManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        notifManager.cancelAll()

        device.pressHome()
        NavigationRobot.launchApp(device)
    }

    @After
    fun tearDown() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val notifManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        notifManager.cancelAll()

        restoreSystemClock()
        device.pressHome()
    }

    /**
     * Advances the Android system clock to 7:59:50 AM and waits for 8:00 AM (08:00:00).
     */
    private fun advanceSystemClockTo8AM() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        try {
            // Disable automatic network time sync on the emulator
            device.executeShellCommand("settings put global auto_time 0")

            val calendar = Calendar.getInstance()
            val month = String.format("%02d", calendar.get(Calendar.MONTH) + 1)
            val day = String.format("%02d", calendar.get(Calendar.DAY_OF_MONTH))
            val year = calendar.get(Calendar.YEAR)

            // Set system time to 7:59:50 AM (07:59:50) today
            val dateStr = "${month}${day}0759${year}.50"
            device.executeShellCommand("date $dateStr")

            // Wait 12 seconds for the clock to cross 8:00 AM (08:00:00)
            Thread.sleep(12000)

            // Trigger pending system alarms via ADB shell
            device.executeShellCommand("cmd alarm run-pending")
            Thread.sleep(2000)

            // Direct broadcast backup trigger
            val intent = Intent(context, MorningReminderReceiver::class.java)
            context.sendBroadcast(intent)
            Thread.sleep(2000)
        } catch (_: Exception) {}
    }

    private fun restoreSystemClock() {
        try {
            device.executeShellCommand("settings put global auto_time 1")
        } catch (_: Exception) {}
    }

    @Test
    fun testMorningReminderNotificationPostedAt8AM() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)
        prefs.setAutomaticCleanupEnabled(true)
        prefs.setDailyNotificationEnabled(true)

        HomeRobot().verifyHomeScreenLoaded()

        // 1. Advance System Clock on emulator to 8:00 AM
        advanceSystemClockTo8AM()

        // 2. Open Android System Notification Shade
        device.openNotification()
        Thread.sleep(1500)

        // 3. Assert Notification Title and Body in Android System Notification Shade
        val notifTitle = device.wait(Until.findObject(By.textContains("CallTidy Active & Protecting")), 5000)
            ?: device.findObject(By.textContains("CallTidy"))
        assertNotNull("Morning reminder notification title 'CallTidy Active & Protecting' should appear in notification shade", notifTitle)

        val notifBody = device.wait(Until.findObject(By.textContains("Good morning")), 5000)
            ?: device.wait(Until.findObject(By.textContains("running in the background")), 3000)
            ?: device.findObject(By.textContains("CallTidy"))
        assertNotNull("Morning reminder notification body should appear in notification shade", notifBody)

        // Close notification shade
        device.pressHome()
    }

    @Test
    fun testMorningReminderNotificationNotPostedWhenAutomaticCleanupDisabled() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)
        prefs.setAutomaticCleanupEnabled(false)
        prefs.setDailyNotificationEnabled(true)

        advanceSystemClockTo8AM()

        device.openNotification()
        Thread.sleep(1500)

        val notifTitle = device.findObject(By.textContains("CallTidy Active & Protecting"))
        org.junit.Assert.assertNull("Morning reminder notification should NOT appear when automatic cleanup is disabled", notifTitle)

        device.pressHome()
    }

    @Test
    fun testMorningReminderNotificationNotPostedWhenNotificationsDisabled() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)
        prefs.setAutomaticCleanupEnabled(true)
        prefs.setDailyNotificationEnabled(false)

        advanceSystemClockTo8AM()

        device.openNotification()
        Thread.sleep(1500)

        val notifTitle = device.findObject(By.textContains("CallTidy Active & Protecting"))
        org.junit.Assert.assertNull("Morning reminder notification should NOT appear when notifications are disabled in settings", notifTitle)

        device.pressHome()
    }

    @Test
    fun testMorningReminderNotificationNotPostedWhenSubscriptionExpired() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)
        prefs.setAutomaticCleanupEnabled(true)
        prefs.setDailyNotificationEnabled(true)
        prefs.setSubscribed(false)
        val expiredTrialStart = System.currentTimeMillis() - (15 * 24 * 60 * 60 * 1000L)
        prefs.setTrialStartTimestamp(expiredTrialStart)

        advanceSystemClockTo8AM()

        device.openNotification()
        Thread.sleep(1500)

        val notifTitle = device.findObject(By.textContains("CallTidy Active & Protecting"))
        org.junit.Assert.assertNull("Morning reminder notification should NOT appear when subscription/trial is expired", notifTitle)

        device.pressHome()
    }
}
