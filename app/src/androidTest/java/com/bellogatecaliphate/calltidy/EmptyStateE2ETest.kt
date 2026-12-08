package com.bellogatecaliphate.calltidy

import android.Manifest
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import androidx.test.uiautomator.UiDevice
import com.bellogatecaliphate.calltidy.helper.CallLogSeeder
import com.bellogatecaliphate.calltidy.robot.HomeRobot
import com.bellogatecaliphate.calltidy.robot.NavigationRobot
import com.bellogatecaliphate.calltidy.robot.RuleMatchType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-End UiAutomator Test verifying cleanup behavior when no rules match or call log is empty.
 */
@RunWith(AndroidJUnit4::class)
class EmptyStateE2ETest {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.WRITE_CALL_LOG,
        Manifest.permission.POST_NOTIFICATIONS,
    )

    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val seeder = CallLogSeeder()

    private val safeNumber = "09012345678"
    private val nonMatchingRuleNumber = "08000000000"

    @Before
    fun setUp() {
        seeder.deleteCallsForNumber(safeNumber)
        device.pressHome()

        seeder.seedCall(safeNumber)
        NavigationRobot.launchApp(device)
    }

    @After
    fun tearDown() {
        seeder.deleteCallsForNumber(safeNumber)
    }

    @Test
    fun testCleanupWithNoMatchingRulesRemovesZeroRecords() {
        HomeRobot()
            .verifyHomeScreenLoaded()
            .openNumbersTab()
            .addRule(nonMatchingRuleNumber, RuleMatchType.EXACT)
            .openHomeTab()
            .clickRunCleanupNow()
            .verifyLastCleanupRemovedCount(0)

        // Verify non-matching record is unaffected in system call log
        assertEquals(1, seeder.getCallCountForNumber(safeNumber))
    }
}
