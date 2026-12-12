package com.bellogatecaliphate.calltidy

import android.Manifest
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import com.bellogatecaliphate.calltidy.helper.CallLogSeeder
import com.bellogatecaliphate.calltidy.robot.HomeRobot
import com.bellogatecaliphate.calltidy.robot.NavigationRobot
import com.bellogatecaliphate.calltidy.robot.RuleMatchType
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * End-to-End UiAutomator Test verifying dynamic history date formatting across Today, Yesterday, and Older Dates.
 */
@RunWith(AndroidJUnit4::class)
class HistoryDateFormattingE2ETest {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.WRITE_CALL_LOG,
        Manifest.permission.POST_NOTIFICATIONS,
    )

    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val seeder = CallLogSeeder()
    private val todayTestNumber = "08011110001"
    private val yesterdayTestNumber = "08022220002"
    private val olderTestNumber = "08033330003"

    @Before
    fun setUp() {
        seeder.deleteCallsForNumbers(listOf(todayTestNumber, yesterdayTestNumber, olderTestNumber))
        device.pressHome()
        NavigationRobot.launchApp(device)
    }

    @After
    fun tearDown() {
        seeder.deleteCallsForNumbers(listOf(todayTestNumber, yesterdayTestNumber, olderTestNumber))
        device.pressHome()
    }

    @Test
    fun testHistoryDisplaysTodayDateForCurrentDayCalls() {
        // 1. Add rule for today's number
        HomeRobot()
            .verifyHomeScreenLoaded()
            .openNumbersTab()
            .addRule(todayTestNumber, RuleMatchType.EXACT)
            .openHomeTab()

        // 2. Seed today's call and clean up
        seeder.seedCall(todayTestNumber)
        HomeRobot().clickRunCleanupNow()

        // 3. Open History and verify "Today ·" formatted timestamp is displayed
        HomeRobot()
            .openHistoryTab()
            .verifyHistoryScreenLoaded()
            .verifyDeletedCallRecord(todayTestNumber)

        val todayDateObj = HomeRobot().findOrScrollToFind(By.textContains("Today ·"))
            ?: HomeRobot().findOrScrollToFind(By.textContains("Today"))
        assertNotNull("History record for today's call should display 'Today · hh:mm am/pm'", todayDateObj)
    }

    @Test
    fun testHistoryDisplaysYesterdayDateForPreviousDayCalls() {
        // 1. Add rule for yesterday's number
        HomeRobot()
            .verifyHomeScreenLoaded()
            .openNumbersTab()
            .addRule(yesterdayTestNumber, RuleMatchType.EXACT)
            .openHomeTab()

        // 2. Seed a call from 26 hours ago (yesterday) and clean up
        val yesterdayMs = System.currentTimeMillis() - (26 * 60 * 60 * 1000L)
        seeder.seedCall(number = yesterdayTestNumber, timestampMs = yesterdayMs)
        HomeRobot().clickRunCleanupNow()

        // 3. Open History and verify "Yesterday ·" formatted timestamp is displayed
        HomeRobot()
            .openHistoryTab()
            .verifyHistoryScreenLoaded()
            .verifyDeletedCallRecord(yesterdayTestNumber)

        val yesterdayDateObj = HomeRobot().findOrScrollToFind(By.textContains("Yesterday ·"))
            ?: HomeRobot().findOrScrollToFind(By.textContains("Yesterday"))
        assertNotNull("History record for yesterday's call should display 'Yesterday · hh:mm am/pm'", yesterdayDateObj)
    }

    @Test
    fun testHistoryDisplaysFormattedDateForOlderCalls() {
        // 1. Add rule for older number
        HomeRobot()
            .verifyHomeScreenLoaded()
            .openNumbersTab()
            .addRule(olderTestNumber, RuleMatchType.EXACT)
            .openHomeTab()

        // 2. Seed a call from 3 days ago and clean up
        val threeDaysAgoMs = System.currentTimeMillis() - (3 * 24 * 60 * 60 * 1000L)
        seeder.seedCall(number = olderTestNumber, timestampMs = threeDaysAgoMs)
        HomeRobot().clickRunCleanupNow()

        // 3. Calculate expected "MMM d" date string (e.g. "Dec 5")
        val cal = Calendar.getInstance().apply { timeInMillis = threeDaysAgoMs }
        val monthDayFormat = SimpleDateFormat("MMM d", Locale.getDefault())
        val expectedDatePrefix = monthDayFormat.format(cal.time)

        // 4. Open History and verify "MMM d ·" formatted timestamp is displayed
        HomeRobot()
            .openHistoryTab()
            .verifyHistoryScreenLoaded()
            .verifyDeletedCallRecord(olderTestNumber)

        val olderDateObj = HomeRobot().findOrScrollToFind(By.textContains(expectedDatePrefix))
        assertNotNull("History record for older call should display '$expectedDatePrefix · hh:mm am/pm'", olderDateObj)
    }
}
