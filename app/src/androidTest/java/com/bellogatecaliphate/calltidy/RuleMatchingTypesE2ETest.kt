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
 * End-to-End UiAutomator Test verifying Exact Number, Starts With, and Ends With rule matching logic.
 */
@RunWith(AndroidJUnit4::class)
class RuleMatchingTypesE2ETest {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.WRITE_CALL_LOG,
        Manifest.permission.POST_NOTIFICATIONS,
    )

    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val seeder = CallLogSeeder()

    private val exactTarget = "08012345678"
    private val startsWithTarget = "08001112223"
    private val endsWithTarget = "07011119999"
    private val safeNumber = "09055556666"

    @Before
    fun setUp() {
        seeder.deleteCallsForNumbers(listOf(exactTarget, startsWithTarget, endsWithTarget, safeNumber))
        device.pressHome()

        seeder.seedCalls(listOf(exactTarget, startsWithTarget, endsWithTarget, safeNumber))
        NavigationRobot.launchApp(device)
    }

    @After
    fun tearDown() {
        seeder.deleteCallsForNumbers(listOf(exactTarget, startsWithTarget, endsWithTarget, safeNumber))
    }

    @Test
    fun testAllRuleTypesMatchAndCleanup() {
        HomeRobot()
            .verifyHomeScreenLoaded()
            .openNumbersTab()
            .addRule(exactTarget, RuleMatchType.EXACT)
            .openNumbersTab()
            .addRule("0800", RuleMatchType.STARTS_WITH)
            .openNumbersTab()
            .addRule("9999", RuleMatchType.ENDS_WITH)
            .verifyRuleDisplayed(exactTarget)
            .verifyRuleDisplayed("0800")
            .verifyRuleDisplayed("9999")
            .openHomeTab()
            .clickRunCleanupNow()
            .verifyLastCleanupRemovedCount(3)

        // System call log verification
        assertEquals(0, seeder.getCallCountForNumber(exactTarget))
        assertEquals(0, seeder.getCallCountForNumber(startsWithTarget))
        assertEquals(0, seeder.getCallCountForNumber(endsWithTarget))
        assertEquals(1, seeder.getCallCountForNumber(safeNumber))
    }
}
