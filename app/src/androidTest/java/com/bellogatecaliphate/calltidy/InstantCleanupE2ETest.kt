package com.bellogatecaliphate.calltidy

import android.Manifest
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import androidx.test.uiautomator.UiDevice
import com.bellogatecaliphate.calltidy.helper.CallLogSeeder
import com.bellogatecaliphate.calltidy.robot.CleanupIntervalOption
import com.bellogatecaliphate.calltidy.robot.HomeRobot
import com.bellogatecaliphate.calltidy.robot.NavigationRobot
import com.bellogatecaliphate.calltidy.robot.RuleMatchType
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-End UiAutomator Test verifying Instant Cleanup Mode configuration and operation.
 */
@RunWith(AndroidJUnit4::class)
class InstantCleanupE2ETest {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.WRITE_CALL_LOG,
        Manifest.permission.POST_NOTIFICATIONS,
    )

    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val seeder = CallLogSeeder()

    private val testNumber = "08088887777"

    @Before
    fun setUp() {
        seeder.deleteCallsForNumber(testNumber)
        device.pressHome()
        NavigationRobot.launchApp(device)
    }

    @After
    fun tearDown() {
        seeder.deleteCallsForNumber(testNumber)
    }

    @Test
    fun testInstantCleanupModeSelectionAndExecution() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()

        HomeRobot()
            .verifyHomeScreenLoaded()
            // Add rule first so the full dashboard with cleanup interval card is active
            .openNumbersTab()
            .addRule(testNumber, RuleMatchType.EXACT)
            .openHomeTab()
            .enableAutomaticCleanup()
            // Configure interval to Instant
            .clickChangeInterval()
            .selectAndSaveInterval(CleanupIntervalOption.INSTANT)

        // Seed call log entry matching rule
        seeder.seedCall(testNumber)
        com.bellogatecaliphate.calltidy.service.CallMonitorService.start(context)

        // Poll up to 5 seconds for instant automatic cleanup
        var remainingCalls = seeder.getCallCountForNumber(testNumber)
        val startTime = System.currentTimeMillis()
        while (remainingCalls > 0 && (System.currentTimeMillis() - startTime) < 5000) {
            Thread.sleep(500)
            remainingCalls = seeder.getCallCountForNumber(testNumber)
        }

        // Verify instant automatic deletion from system call log
        org.junit.Assert.assertEquals("Call record should be instantly deleted from call log in Instant mode", 0, remainingCalls)

        // Verify History tab displays the deleted record
        HomeRobot()
            .openHistoryTab()
            .verifyHistoryScreenLoaded()
            .verifyDeletedCallRecord(testNumber)
    }
}
