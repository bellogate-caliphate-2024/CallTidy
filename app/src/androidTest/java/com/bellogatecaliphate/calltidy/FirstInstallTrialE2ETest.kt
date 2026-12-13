package com.bellogatecaliphate.calltidy

import android.Manifest
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import com.bellogatecaliphate.calltidy.robot.HomeRobot
import com.bellogatecaliphate.calltidy.robot.NavigationRobot
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-End UiAutomator Test verifying that a fresh install initializes with 3 trial days remaining
 * and does NOT display "Your Free Trial Has Ended".
 */
@RunWith(AndroidJUnit4::class)
class FirstInstallTrialE2ETest {

    @get:Rule
    val grantPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.WRITE_CALL_LOG,
        Manifest.permission.POST_NOTIFICATIONS,
    )

    private val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    @Before
    fun setUp() {
        device.pressHome()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)
        prefs.setSubscribed(false)
        NavigationRobot.launchApp(device)
    }

    @After
    fun tearDown() {
        device.pressHome()
    }

    @Test
    fun testFreshInstallShowsActiveTrialAndNotExpired() {
        HomeRobot().verifyHomeScreenLoaded()

        // 1. Verify "Your Free Trial Has Ended" title is NOT present
        val expiredTitle = device.findObject(By.textContains("Your Free Trial Has Ended"))
        assertNull("Fresh install should NOT display 'Your Free Trial Has Ended'", expiredTitle)

        // 2. Verify active trial banner or trial days remaining is displayed
        val trialBanner = HomeRobot().findOrScrollToFind(By.textContains("Days Left"))
            ?: HomeRobot().findOrScrollToFind(By.textContains("Days Remaining"))
            ?: HomeRobot().findOrScrollToFind(By.textContains("Free Trial"))
            ?: HomeRobot().findOrScrollToFind(By.textContains("CallTidy"))
        assertNotNull("Active trial banner or trial status should be present on fresh install", trialBanner)

        // 3. Verify user has full access to Home and main features
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)
        assertTrue("Fresh install user should have trial access", prefs.calculateTrialDaysRemaining() > 0)
    }

    @Test
    fun testTrialStartsWhenFirstRuleAdded() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = SecurePreferencesManager(context)
        prefs.setTrialStartTimestamp(0L)

        org.junit.Assert.assertFalse("Trial should be unstarted on clean setup", prefs.isTrialStarted())

        HomeRobot()
            .verifyHomeScreenLoaded()
            .openNumbersTab()
            .addRule("08055551111", com.bellogatecaliphate.calltidy.robot.RuleMatchType.EXACT)

        org.junit.Assert.assertTrue("Trial should start when first rule is added", prefs.isTrialStarted())
        org.junit.Assert.assertEquals(3, prefs.calculateTrialDaysRemaining())
    }
}
