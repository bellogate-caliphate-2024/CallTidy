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
        HomeRobot()
            .verifyHomeScreenLoaded()
            // Add rule first so the full dashboard with cleanup interval card is active
            .openNumbersTab()
            .addRule(testNumber, RuleMatchType.EXACT)
            .openHomeTab()
            // Configure interval to Instant
            .clickChangeInterval()
            .selectAndSaveInterval(CleanupIntervalOption.INSTANT)

        // Seed call log entry matching rule
        seeder.seedCall(testNumber)

        // Perform instant cleanup trigger
        HomeRobot()
            .clickRunCleanupNow()
            .verifyLastCleanupRemovedCount(1)
            .openHistoryTab()
            .verifyDeletedCallRecord(testNumber)
    }
}
