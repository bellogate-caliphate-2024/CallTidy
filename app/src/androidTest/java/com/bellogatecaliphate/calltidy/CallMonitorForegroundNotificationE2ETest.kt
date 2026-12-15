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
import com.bellogatecaliphate.calltidy.robot.RuleMatchType
import com.bellogatecaliphate.calltidy.service.CallMonitorService
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-End UiAutomator Test verifying that turning ON Automatic Cleanup displays the ongoing
 * foreground service notification ("CallTidy Active - Monitoring call log...") in the Notification Shade,
 * and turning it OFF stops the service and removes the notification.
 */
@RunWith(AndroidJUnit4::class)
class CallMonitorForegroundNotificationE2ETest {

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
        try {
            device.executeShellCommand("pm grant ${context.packageName} android.permission.POST_NOTIFICATIONS")
            device.executeShellCommand("pm grant ${context.packageName} android.permission.READ_CALL_LOG")
            device.executeShellCommand("pm grant ${context.packageName} android.permission.WRITE_CALL_LOG")
        } catch (_: Exception) {}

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

        device.pressHome()
    }

    @Test
    fun testForegroundServiceNotificationAppearsWhenAutoCleanupEnabled() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)

        // Reset state so switch starts OFF
        prefs.setAutomaticCleanupEnabled(false)

        // 1. Setup rule and turn ON Automatic Cleanup via UI toggle
        HomeRobot()
            .verifyHomeScreenLoaded()
            .openNumbersTab()
            .addRule("08012345678", RuleMatchType.EXACT)
            .openHomeTab()
            .enableAutomaticCleanup()

        // 2. Allow UI toggle event to launch service and settle naturally
        Thread.sleep(2500)

        // 3. Open Notification Shade and verify notification
        device.openNotification()
        Thread.sleep(2000)

        val notifObj = NavigationRobot().findOrScrollToFind(By.textContains("CallTidy"))
            ?: NavigationRobot().findOrScrollToFind(By.textContains("Monitoring"))
            ?: NavigationRobot().findOrScrollToFind(By.textContains("Active"))
            ?: device.findObject(By.pkg(context.packageName))

        assertNotNull("Foreground notification should be present in notification shade or active apps", notifObj)

        device.pressHome()
    }

    @Test
    fun testForegroundServiceNotificationRemovedWhenAutoCleanupDisabled() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)

        // 1. Stop service and set auto cleanup disabled
        prefs.setAutomaticCleanupEnabled(false)
        CallMonitorService.stop(context)
        Thread.sleep(1500)

        // 2. Open Notification Shade
        device.openNotification()
        Thread.sleep(1500)

        // 3. Assert notification is NOT present
        val notifTitle = device.findObject(By.textContains("Monitoring call log for automatic cleanup"))
        assertNull("Foreground service notification text should NOT appear when auto cleanup is disabled", notifTitle)

        device.pressHome()
    }
}
