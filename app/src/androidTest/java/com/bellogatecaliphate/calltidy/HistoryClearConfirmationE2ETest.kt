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
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-End UiAutomator Test verifying that clearing history displays the "Clear History?" confirmation dialog
 * and that confirming via "Delete" clears deleted call records.
 */
@RunWith(AndroidJUnit4::class)
class HistoryClearConfirmationE2ETest {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.WRITE_CALL_LOG,
        Manifest.permission.POST_NOTIFICATIONS,
    )

    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val seeder = CallLogSeeder()
    private val testNumber = "08077776666"

    @Before
    fun setUp() {
        seeder.deleteCallsForNumber(testNumber)
        device.pressHome()

        seeder.seedCall(testNumber)
        NavigationRobot.launchApp(device)
    }

    @After
    fun tearDown() {
        seeder.deleteCallsForNumber(testNumber)
    }

    @Test
    fun testClearHistory_displaysConfirmationDialogAndClearsLogs() {
        HomeRobot()
            .verifyHomeScreenLoaded()
            .openNumbersTab()
            .addRule(testNumber, RuleMatchType.EXACT)
            .openHomeTab()
            .clickRunCleanupNow()
            .openHistoryTab()
            .clickClearHistory()
            .verifyEmptyHistoryDisplayed()
    }
}
