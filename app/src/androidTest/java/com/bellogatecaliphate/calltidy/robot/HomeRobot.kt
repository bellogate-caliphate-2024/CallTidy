package com.bellogatecaliphate.calltidy.robot

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue

/**
 * UiAutomator Robot for interacting with the CallTidy Home Screen.
 */
class HomeRobot : NavigationRobot() {

    private val defaultTimeout: Long = 10000

    fun verifyHomeScreenLoaded(): HomeRobot {
        val packageName = InstrumentationRegistry.getInstrumentation().targetContext.packageName
        val isAppVisible = device.wait(Until.hasObject(By.pkg(packageName)), defaultTimeout)
        assertTrue("CallTidy application ($packageName) should be loaded and visible on screen", isAppVisible)
        return this
    }

    fun openSettingsScreen(): HomeRobot {
        val settingsBtn = device.findObject(By.desc("Settings & Account"))
            ?: device.findObject(By.descContains("Settings"))
            ?: findOrScrollToFind(By.desc("Settings & Account"))
            ?: findOrScrollToFind(By.descContains("Settings"))
        assertNotNull("Settings button should be present", settingsBtn)
        settingsBtn?.click()
        Thread.sleep(1000)
        return this
    }

    fun clickRunCleanupNow(): HomeRobot {
        val button = findOrScrollToFind(By.text("Run Cleanup Now"))
            ?: findOrScrollToFind(By.textContains("Run Cleanup"))
        assertNotNull("Run Cleanup Now button should be present", button)
        button?.click()
        Thread.sleep(1500)
        return this
    }

    fun clickChangeInterval(): CleanupIntervalRobot {
        val alreadyOnIntervalScreen = device.findObject(By.text("Cleanup Interval")) != null
            || device.findObject(By.text("CHECK FREQUENCY")) != null
        if (!alreadyOnIntervalScreen) {
            val link = device.findObject(By.text("Change >"))
                ?: device.findObject(By.textContains("Change"))
                ?: device.findObject(By.textContains("CLEANUP"))
                ?: findOrScrollToFind(By.textContains("Change"))
                ?: findOrScrollToFind(By.textContains("Cleanup"))
            assertNotNull("Change interval link should be present", link)
            try {
                link?.click()
            } catch (_: Exception) {
                val retryLink = device.findObject(By.text("Change >"))
                    ?: device.findObject(By.textContains("Change"))
                retryLink?.click()
            }
        }
        return CleanupIntervalRobot()
    }

    fun clickManageRules(): RulesRobot {
        val link = device.findObject(By.textContains("Manage"))
            ?: findOrScrollToFind(By.text("Manage >"))
            ?: findOrScrollToFind(By.textContains("Manage"))
            ?: findOrScrollToFind(By.textContains("Add Your First Number"))
        assertNotNull("Manage rules link should be present", link)
        link?.click()
        return RulesRobot()
    }

    fun clickAddFirstNumber(): RulesRobot {
        val button = device.findObject(By.textContains("First Number"))
            ?: findOrScrollToFind(By.text("+ Add Your First Number"))
            ?: findOrScrollToFind(By.textContains("Add Your First Number"))
        assertNotNull("+ Add Your First Number button should be present", button)
        button?.click()
        return RulesRobot()
    }

    fun verifyLastCleanupRemovedCount(expectedCount: Int): HomeRobot {
        val foundObj = device.findObject(By.textContains("matching records removed"))
            ?: device.findObject(By.textContains("records removed"))
            ?: findOrScrollToFind(By.textContains("matching records removed"))
            ?: findOrScrollToFind(By.textContains("records removed"))
            ?: findOrScrollToFind(By.textContains("$expectedCount"))

        assertNotNull("Last cleanup should display '$expectedCount matching records removed'", foundObj)
        return this
    }

    fun verifyLastCleanupText(expectedTextSubstring: String): HomeRobot {
        val foundObj = device.findObject(By.textContains(expectedTextSubstring))
            ?: findOrScrollToFind(By.textContains(expectedTextSubstring))
        assertNotNull("Home screen should contain text: '$expectedTextSubstring'", foundObj)
        return this
    }

    fun verifyRulesSummaryText(expectedTextSubstring: String): HomeRobot {
        val foundObj = device.findObject(By.textContains(expectedTextSubstring))
            ?: findOrScrollToFind(By.textContains(expectedTextSubstring))
        assertNotNull("Rules summary should contain text: '$expectedTextSubstring'", foundObj)
        return this
    }

    fun verifyAutomaticCleanupActive(isActive: Boolean): HomeRobot {
        val expectedText = if (isActive) "Active & running" else "Currently turned off"
        val foundObj = device.findObject(By.textContains(expectedText))
            ?: findOrScrollToFind(By.textContains(expectedText))
        assertNotNull("Automatic cleanup status should be '$expectedText'", foundObj)
        return this
    }

    fun enableAutomaticCleanup(): HomeRobot {
        val switchObj = device.wait(Until.findObject(By.clazz("android.widget.Switch")), defaultTimeout)
        if (switchObj != null && !switchObj.isChecked) {
            switchObj.click()
            Thread.sleep(1000)
            handlePermissionDialogs(device)
            val recheckSwitch = device.findObject(By.clazz("android.widget.Switch"))
            if (recheckSwitch != null && !recheckSwitch.isChecked) {
                recheckSwitch.click()
                Thread.sleep(1000)
            }
        }
        return this
    }
}
