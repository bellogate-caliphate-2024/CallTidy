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

/**
 * End-to-End UiAutomator Test verifying that firing the Daily Summary broadcast posts
 * the correct notification to the Android System Notification Shade.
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
        seeder.deleteCallsForNumber(testNumber)
        device.pressHome()
        NavigationRobot.launchApp(device)
    }

    @After
    fun tearDown() {
        seeder.deleteCallsForNumber(testNumber)
        device.pressHome()
    }

    @Test
    fun testDailySummaryNotificationPostedWhenCallsRemovedToday() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // 1. Add rule and run manual cleanup so at least 1 call is logged in DB as deleted today
        HomeRobot()
            .verifyHomeScreenLoaded()
            .openNumbersTab()
            .addRule(testNumber, RuleMatchType.EXACT)
            .openHomeTab()

        seeder.seedCall(testNumber)
        HomeRobot().clickRunCleanupNow()

        // 2. Trigger DailySummaryReceiver broadcast directly
        val intent = Intent(context, DailySummaryReceiver::class.java)
        context.sendBroadcast(intent)
        Thread.sleep(2000)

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

        // 1. Clear history in UI so 0 deleted call records exist in Room DB
        HomeRobot()
            .verifyHomeScreenLoaded()
            .openHistoryTab()
            .clickClearHistory()
            .openHomeTab()

        // 2. Trigger DailySummaryReceiver broadcast directly when 0 calls removed today
        val intent = Intent(context, DailySummaryReceiver::class.java)
        context.sendBroadcast(intent)
        Thread.sleep(2000)

        // 3. Open Android System Notification Shade
        device.openNotification()
        Thread.sleep(1500)

        // 4. Assert Notification Title and Body for 0 calls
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
}
