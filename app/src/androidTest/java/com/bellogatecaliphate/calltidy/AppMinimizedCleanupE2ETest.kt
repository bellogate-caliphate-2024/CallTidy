package com.bellogatecaliphate.calltidy

import android.Manifest
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import androidx.test.uiautomator.UiDevice
import com.bellogatecaliphate.calltidy.helper.CallLogSeeder
import com.bellogatecaliphate.calltidy.robot.CleanupIntervalOption
import com.bellogatecaliphate.calltidy.robot.HomeRobot
import com.bellogatecaliphate.calltidy.robot.NavigationRobot
import com.bellogatecaliphate.calltidy.robot.RuleMatchType
import com.bellogatecaliphate.calltidy.service.CallMonitorService
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-End UiAutomator Test verifying automatic call cleanup works when CallTidy is MINIMIZED (in background).
 */
@RunWith(AndroidJUnit4::class)
class AppMinimizedCleanupE2ETest {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.WRITE_CALL_LOG,
        Manifest.permission.POST_NOTIFICATIONS,
    )

    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val seeder = CallLogSeeder()
    private val minimizedTestNumber = "08077776666"

    @Before
    fun setUp() {
        seeder.deleteCallsForNumber(minimizedTestNumber)
        device.pressHome()
        NavigationRobot.launchApp(device)
    }

    @After
    fun tearDown() {
        seeder.deleteCallsForNumber(minimizedTestNumber)
    }

    @Test
    fun testAutomaticCleanupExecutesWhenAppIsMinimized() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        HomeRobot()
            .verifyHomeScreenLoaded()
            // 1. Add rule first so the full dashboard with cleanup interval card is rendered
            .openNumbersTab()
            .addRule(minimizedTestNumber, RuleMatchType.EXACT)
            .openHomeTab()
            .enableAutomaticCleanup()
            // 2. Set Instant mode
            .clickChangeInterval()
            .selectAndSaveInterval(CleanupIntervalOption.INSTANT)

        // 3. MINIMIZE THE APP (send CallTidy to background)
        device.pressHome()
        Thread.sleep(1000)

        // 4. SEED CALL RECORD WHILE APP IS MINIMIZED
        seeder.seedCall(minimizedTestNumber)

        // Trigger service cleanup check while app is minimized
        CallMonitorService.start(context)

        // 5. Poll up to 6 seconds for background service cleanup
        var remainingCalls = seeder.getCallCountForNumber(minimizedTestNumber)
        val startTime = System.currentTimeMillis()
        while (remainingCalls > 0 && (System.currentTimeMillis() - startTime) < 6000) {
            Thread.sleep(500)
            remainingCalls = seeder.getCallCountForNumber(minimizedTestNumber)
        }

        // VERIFY BACKGROUND DELETION WHILE STILL MINIMIZED
        assertEquals("Record should be deleted from call log while app is minimized", 0, remainingCalls)

        // 6. RE-LAUNCH APP AND VERIFY UI STATUS UPDATED
        NavigationRobot.launchApp(device)

        HomeRobot()
            .verifyHomeScreenLoaded()
            .verifyLastCleanupRemovedCount(1)
            .openHistoryTab()
            .verifyDeletedCallRecord(minimizedTestNumber)
    }
}
