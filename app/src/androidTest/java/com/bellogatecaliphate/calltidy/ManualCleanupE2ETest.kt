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
 * End-to-End UiAutomator Test verifying manual call log cleanup behavior in CallTidy.
 */
@RunWith(AndroidJUnit4::class)
class ManualCleanupE2ETest {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.WRITE_CALL_LOG,
        Manifest.permission.POST_NOTIFICATIONS,
    )

    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val seeder = CallLogSeeder()

    private val targetNumber1 = "08011112222"
    private val targetNumber2 = "08011113333"
    private val targetNumber3 = "08011114444"
    private val nonMatchingNumber = "09099998888"

    @Before
    fun setUp() {
        seeder.deleteCallsForNumbers(listOf(targetNumber1, targetNumber2, targetNumber3, nonMatchingNumber))
        device.pressHome()

        seeder.seedCalls(listOf(targetNumber1, targetNumber2, targetNumber3, nonMatchingNumber))
        assertEquals(1, seeder.getCallCountForNumber(targetNumber1))
        assertEquals(1, seeder.getCallCountForNumber(targetNumber2))
        assertEquals(1, seeder.getCallCountForNumber(targetNumber3))
        assertEquals(1, seeder.getCallCountForNumber(nonMatchingNumber))

        NavigationRobot.launchApp(device)
    }

    @After
    fun tearDown() {
        seeder.deleteCallsForNumbers(listOf(targetNumber1, targetNumber2, targetNumber3, nonMatchingNumber))
    }

    @Test
    fun testManualCleanupRemovesMatchingCallLogs() {
        HomeRobot()
            .verifyHomeScreenLoaded()
            .openNumbersTab()
            .addRule(targetNumber1, RuleMatchType.EXACT)
            .openNumbersTab()
            .addRule("0801111", RuleMatchType.STARTS_WITH) // Matches targetNumber2 & targetNumber3
            .verifyRuleDisplayed(targetNumber1)
            .openHomeTab()
            .clickRunCleanupNow()
            .verifyLastCleanupRemovedCount(3)
            .openHistoryTab()
            .verifyHistoryScreenLoaded()
            .verifyDeletedCallRecord(targetNumber1)
            .verifyDeletedCallRecord(targetNumber2)
            .verifyDeletedCallRecord(targetNumber3)

        // System call log verification: 3 target numbers removed, non-matching number remains
        assertEquals(0, seeder.getCallCountForNumber(targetNumber1))
        assertEquals(0, seeder.getCallCountForNumber(targetNumber2))
        assertEquals(0, seeder.getCallCountForNumber(targetNumber3))
        assertEquals(1, seeder.getCallCountForNumber(nonMatchingNumber))
    }
}
