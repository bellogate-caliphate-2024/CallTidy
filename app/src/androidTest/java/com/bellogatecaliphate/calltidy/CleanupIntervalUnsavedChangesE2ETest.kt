package com.bellogatecaliphate.calltidy

import android.Manifest
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import androidx.test.uiautomator.UiDevice
import com.bellogatecaliphate.calltidy.robot.CleanupIntervalOption
import com.bellogatecaliphate.calltidy.robot.HomeRobot
import com.bellogatecaliphate.calltidy.robot.NavigationRobot
import com.bellogatecaliphate.calltidy.robot.RuleMatchType
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-End UiAutomator Test verifying that selecting a new cleanup interval frequency
 * and attempting to navigate back without pressing save triggers the "Save Changes?" confirmation dialog.
 */
@RunWith(AndroidJUnit4::class)
class CleanupIntervalUnsavedChangesE2ETest {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.WRITE_CALL_LOG,
        Manifest.permission.POST_NOTIFICATIONS,
    )

    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    @Before
    fun setUp() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager(context)
        prefs.setCleanupIntervalMinutes(0)

        device.pressHome()
        NavigationRobot.launchApp(device)
    }

    @Test
    fun testUnsavedIntervalChanges_clickingYesSavesInterval() {
        HomeRobot()
            .verifyHomeScreenLoaded()
            .openNumbersTab()
            .addRule("08099998888", RuleMatchType.EXACT)
            .openHomeTab()
            .clickChangeInterval()
            .selectInterval(CleanupIntervalOption.EVERY_10_MIN)
            .pressBackToTriggerUnsavedDialog()
            .confirmUnsavedChanges(shouldSave = true)
            .verifyLastCleanupText("Every 10 minutes")
    }

    @Test
    fun testUnsavedIntervalChanges_clickingNoDiscardsChanges() {
        HomeRobot()
            .verifyHomeScreenLoaded()
            .openNumbersTab()
            .addRule("08099998888", RuleMatchType.EXACT)
            .openHomeTab()
            .clickChangeInterval()
            .selectInterval(CleanupIntervalOption.EVERY_30_MIN)
            .pressBackToTriggerUnsavedDialog()
            .confirmUnsavedChanges(shouldSave = false)
            .verifyLastCleanupText("Instant")
    }
}
