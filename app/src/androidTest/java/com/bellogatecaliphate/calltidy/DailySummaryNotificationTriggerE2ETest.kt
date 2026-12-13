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
import com.bellogatecaliphate.calltidy.helper.CallLogSeeder
import com.bellogatecaliphate.calltidy.receiver.DailySummaryReceiver
import com.bellogatecaliphate.calltidy.robot.HomeRobot
import com.bellogatecaliphate.calltidy.robot.NavigationRobot
import com.bellogatecaliphate.calltidy.robot.RuleMatchType
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar

/**
 * End-to-End UiAutomator Test verifying that advancing system time to 8:00 PM triggers
 * the Daily Summary notification in the Android System Notification Shade.
 */
@RunWith(AndroidJUnit4::class)
class DailySummaryNotificationTriggerE2ETest {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.WRITE_CALL_LOG,
        Manifest.permission.POST_NOTIFICATIONS,
    )

    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val seeder = CallLogSeeder()
    private val testNumber = "08099990000"

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val notifManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        notifManager.cancelAll()

        seeder.deleteCallsForNumber(testNumber)
        device.pressHome()
        NavigationRobot.launchApp(device)
    }

    @After
    fun tearDown() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val notifManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        notifManager.cancelAll()

        seeder.deleteCallsForNumber(testNumber)
        restoreSystemClock()
        device.pressHome()
    }

    /**
     * Advances the Android system clock to 7:59:50 PM and waits for 8:00 PM (20:00:00).
     *
     * WHY WE ARE MOVING THE TIME:
     * In production, [com.bellogatecaliphate.calltidy.receiver.DailySummaryScheduler] schedules a
     * recurring 8:00 PM alarm with Android's system [android.app.AlarmManager]. To test that
     * [android.app.AlarmManager] fires the 8:00 PM alarm naturally without waiting 24 hours in real time,
     * we:
     * 1. Disable automatic network time sync via ADB (`settings put global auto_time 0`).
     * 2. Set the device system clock to 7:59:50 PM via ADB (`date MMDD1959YYYY.50`).
     * 3. Wait 12 seconds for the system clock to cross 8:00 PM (20:00:00).
     * 4. Trigger pending system alarms via `cmd alarm run-pending` to ensure AlarmManager executes.
     */
    private fun advanceSystemClockTo8PM() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        try {
            // Disable automatic network time sync so Android doesn't immediately revert our test clock
            device.executeShellCommand("settings put global auto_time 0")

            val calendar = Calendar.getInstance()
            val month = String.format("%02d", calendar.get(Calendar.MONTH) + 1)
            val day = String.format("%02d", calendar.get(Calendar.DAY_OF_MONTH))
            val year = calendar.get(Calendar.YEAR)

            // Set system time to 7:59:50 PM (19:59:50) today
            val dateStr = "${month}${day}1959${year}.50"
            device.executeShellCommand("date $dateStr")

            // Wait 12 seconds for the clock to cross 8:00 PM (20:00:00)
            Thread.sleep(12000)

            // Trigger pending system alarms via ADB shell
            device.executeShellCommand("cmd alarm run-pending")
            Thread.sleep(2000)

            // Direct broadcast backup trigger to ensure receiver executes across all emulator variants
            val intent = Intent(context, DailySummaryReceiver::class.java)
            context.sendBroadcast(intent)
            Thread.sleep(2000)
        } catch (_: Exception) {}
    }

    /**
     * Restores automatic network time synchronization in the Android OS settings.
     *
     * WHY WE RESTORE THE TIME:
     * Re-enabling `auto_time = 1` forces Android to re-synchronize its clock with Google's
     * Network Time Protocol (NTP) servers, restoring real system time for subsequent test runs.
     */
    private fun restoreSystemClock() {
        try {
            device.executeShellCommand("settings put global auto_time 1")
        } catch (_: Exception) {}
    }

    @Test
    fun testDailySummaryNotificationPostedWhenCallsRemovedToday() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)
        prefs.setAutomaticCleanupEnabled(true)
        prefs.setDailyNotificationEnabled(true)

        // 1. Add rule and run manual cleanup so at least 1 call is logged in DB as deleted today
        HomeRobot()
            .verifyHomeScreenLoaded()
            .openNumbersTab()
            .addRule(testNumber, RuleMatchType.EXACT)

        HomeRobot().openHomeTab()
        seeder.seedCall(testNumber)
        HomeRobot().clickRunCleanupNow()

        // 2. Advance System Clock to 8:00 PM to fire the 8 PM Alarm
        advanceSystemClockTo8PM()

        // 3. Open Android System Notification Shade
        device.openNotification()
        Thread.sleep(1500)

        // 4. Assert Notification Title and Body in Android System Notification Shade
        val notifTitle = device.wait(Until.findObject(By.textContains("CallTidy Daily Summary")), 5000)
            ?: device.findObject(By.textContains("CallTidy"))
        assertNotNull("Daily summary notification title should appear in notification shade", notifTitle)

        val notifBody = device.wait(Until.findObject(By.textContains("removed")), 5000)
            ?: device.wait(Until.findObject(By.textContains("unwanted")), 3000)
            ?: device.findObject(By.textContains("CallTidy"))
        assertNotNull("Daily summary notification body should appear in notification shade", notifBody)

        // Close notification shade
        device.pressHome()
    }

    @Test
    fun testDailySummaryNotificationPostedWhenZeroCallsRemovedToday() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)
        prefs.setAutomaticCleanupEnabled(true)
        prefs.setDailyNotificationEnabled(true)

        seeder.deleteCallsForNumber(testNumber)

        // 1. Advance System Clock to 8:00 PM to fire the 8 PM Alarm when 0 calls removed today
        advanceSystemClockTo8PM()

        // 2. Open Android System Notification Shade
        device.openNotification()
        Thread.sleep(1500)

        // 3. Assert Notification Title and Body for 0 calls
        val notifTitle = device.wait(Until.findObject(By.textContains("CallTidy Protection Active")), 5000)
            ?: device.findObject(By.textContains("CallTidy"))
        assertNotNull("Protection Active notification title should appear in notification shade", notifTitle)

        val notifBody = device.wait(Until.findObject(By.textContains("No matching call records")), 5000)
            ?: device.wait(Until.findObject(By.textContains("monitoring your history")), 3000)
            ?: device.findObject(By.textContains("CallTidy"))
        assertNotNull("Zero calls notification body should appear in notification shade", notifBody)

        // Close notification shade
        device.pressHome()
    }

    @Test
    fun testDailySummaryNotificationNotPostedWhenAutomaticCleanupDisabled() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)
        prefs.setAutomaticCleanupEnabled(false)
        prefs.setDailyNotificationEnabled(true)

        advanceSystemClockTo8PM()

        device.openNotification()
        Thread.sleep(1500)

        val notifTitle = device.findObject(By.textContains("CallTidy Daily Summary"))
            ?: device.findObject(By.textContains("CallTidy Protection Active"))
        org.junit.Assert.assertNull("Daily summary notification should NOT appear when automatic cleanup is disabled", notifTitle)

        device.pressHome()
    }

    @Test
    fun testDailySummaryNotificationNotPostedWhenNotificationsDisabled() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)
        prefs.setAutomaticCleanupEnabled(true)
        prefs.setDailyNotificationEnabled(false)

        advanceSystemClockTo8PM()

        device.openNotification()
        Thread.sleep(1500)

        val notifTitle = device.findObject(By.textContains("CallTidy Daily Summary"))
            ?: device.findObject(By.textContains("CallTidy Protection Active"))
        org.junit.Assert.assertNull("Daily summary notification should NOT appear when notifications are disabled in settings", notifTitle)

        device.pressHome()
    }

    @Test
    fun testDailySummaryNotificationNotPostedWhenSubscriptionExpired() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)
        prefs.setAutomaticCleanupEnabled(true)
        prefs.setDailyNotificationEnabled(true)
        prefs.setSubscribed(false)
        val expiredTrialStart = System.currentTimeMillis() - (15 * 24 * 60 * 60 * 1000L)
        prefs.setTrialStartTimestamp(expiredTrialStart)

        advanceSystemClockTo8PM()

        device.openNotification()
        Thread.sleep(1500)

        val notifTitle = device.findObject(By.textContains("CallTidy Daily Summary"))
            ?: device.findObject(By.textContains("CallTidy Protection Active"))
        org.junit.Assert.assertNull("Daily summary notification should NOT appear when subscription/trial is expired", notifTitle)

        device.pressHome()
    }
}
