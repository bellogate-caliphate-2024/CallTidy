package com.bellogatecaliphate.calltidy

import android.Manifest
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import androidx.test.uiautomator.UiDevice
import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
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
 * End-to-End UiAutomator Test verifying cleanup interval selection (5m, 10m, 30m, 60m)
 * and verifying that matching call records are NOT deleted before the interval elapses,
 * but ARE automatically deleted once the interval elapses.
 */
@RunWith(AndroidJUnit4::class)
class IntervalCleanupE2ETest {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.WRITE_CALL_LOG,
        Manifest.permission.POST_NOTIFICATIONS,
    )

    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val seeder = CallLogSeeder()
    private val testNumber = "08055554444"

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
    fun test5MinuteIntervalCleanup() {
        verifyIntervalTimeGatedCleanup(
            option = CleanupIntervalOption.EVERY_5_MIN,
            expectedUiText = "Every 5 minutes",
            intervalMinutes = 5,
        )
    }

    @Test
    fun test10MinuteIntervalCleanup() {
        verifyIntervalTimeGatedCleanup(
            option = CleanupIntervalOption.EVERY_10_MIN,
            expectedUiText = "Every 10 minutes",
            intervalMinutes = 10,
        )
    }

    @Test
    fun test30MinuteIntervalCleanup() {
        verifyIntervalTimeGatedCleanup(
            option = CleanupIntervalOption.EVERY_30_MIN,
            expectedUiText = "Every 30 minutes",
            intervalMinutes = 30,
        )
    }

    @Test
    fun test1HourIntervalCleanup() {
        verifyIntervalTimeGatedCleanup(
            option = CleanupIntervalOption.EVERY_1_HOUR,
            expectedUiText = "Every 1 hour",
            intervalMinutes = 60,
        )
    }

    private fun verifyIntervalTimeGatedCleanup(
        option: CleanupIntervalOption,
        expectedUiText: String,
        intervalMinutes: Int,
    ) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)
        prefs.setLastCleanupTimestampMs(System.currentTimeMillis())

        HomeRobot()
            .verifyHomeScreenLoaded()
            // 1. Add rule first so the full dashboard with cleanup interval card is active
            .openNumbersTab()
            .addRule(testNumber, RuleMatchType.EXACT)
            .openHomeTab()
            .enableAutomaticCleanup()
            // 2. Select interval option in UI
            .clickChangeInterval()
            .selectAndSaveInterval(option)
            .verifyLastCleanupText(expectedUiText)

        prefs.setCleanupIntervalMinutes(intervalMinutes)
        prefs.setLastCleanupTimestampMs(System.currentTimeMillis())
        Thread.sleep(500)

        // 3. Set last cleanup timestamp as NOW FIRST so ContentObserver sees interval NOT elapsed
        prefs.setLastCleanupTimestampMs(System.currentTimeMillis())

        // Seed call records
        seeder.seedCall(testNumber)
        seeder.seedCall(testNumber)
        Thread.sleep(1500)

        // ASSERTION: Before interval elapses, call records are NOT deleted
        assertEquals(
            "Call record should NOT be deleted before $intervalMinutes minutes elapse",
            2,
            seeder.getCallCountForNumber(testNumber),
        )

        // 4. Simulate time passing past the configured interval (e.g. intervalMinutes + 1)
        val elapsedMs = (intervalMinutes + 1) * 60 * 1000L
        val pastTimestamp = System.currentTimeMillis() - elapsedMs
        prefs.setLastCleanupTimestampMs(pastTimestamp)

        // Trigger service cleanup check directly
        CallMonitorService.start(context)
        Thread.sleep(3000)

        // ASSERTION: After interval elapses, call records ARE automatically deleted
        assertEquals(
            "Call records should BE deleted after $intervalMinutes minutes elapse",
            0,
            seeder.getCallCountForNumber(testNumber),
        )
    }
}
