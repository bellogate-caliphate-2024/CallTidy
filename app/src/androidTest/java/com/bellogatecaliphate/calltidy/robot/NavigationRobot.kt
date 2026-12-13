package com.bellogatecaliphate.calltidy.robot

import android.content.Context
import android.content.Intent
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.UiScrollable
import androidx.test.uiautomator.UiSelector
import androidx.test.uiautomator.Until
import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import org.junit.Assert.assertNotNull

/**
 * Robot for driving bottom bar navigation between Home, Numbers (Rules), and History screens.
 */
open class NavigationRobot {

    protected val device: UiDevice = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    protected val timeout: Long = 8000

    fun openHomeTab(): HomeRobot {
        handlePermissionDialogs(device)
        var tabElement = device.wait(Until.findObject(By.desc("Home")), 2000)
            ?: device.findObject(By.text("Home"))
        if (tabElement == null) {
            // If on sub-screen like AddNumberScreen, press back to return to main dashboard
            device.pressBack()
            Thread.sleep(800)
            tabElement = device.findObject(By.desc("Home")) ?: device.findObject(By.text("Home"))
        }
        try {
            tabElement?.click()
        } catch (_: Exception) {}
        return HomeRobot()
    }

    fun openNumbersTab(): RulesRobot {
        handlePermissionDialogs(device)
        val alreadyOnRulesScreen = device.findObject(By.textContains("Your Number Rules")) != null
            || device.findObject(By.textContains("SAVED NUMBER RULES")) != null
            || device.findObject(By.textContains("Add a number rule")) != null
        if (alreadyOnRulesScreen) {
            return RulesRobot()
        }

        val tabElement = device.wait(Until.findObject(By.desc("Numbers")), 3000)
            ?: device.wait(Until.findObject(By.text("Numbers")), 2000)

        if (tabElement != null) {
            try {
                tabElement.click()
            } catch (_: Exception) {}
        } else {
            val addBtn = device.findObject(By.textContains("Add"))
                ?: device.findObject(By.textContains("First"))
                ?: device.findObject(By.textContains("Manage"))
                ?: findOrScrollToFind(By.textContains("Add"))
            assertNotNull("Should find Numbers tab or Add Number button", addBtn)
            try {
                addBtn?.click()
            } catch (_: Exception) {}
        }
        return RulesRobot()
    }

    fun openHistoryTab(): HistoryRobot {
        handlePermissionDialogs(device)
        var tabElement = device.wait(Until.findObject(By.text("History")), 2000)
            ?: device.wait(Until.findObject(By.desc("History")), 2000)
            ?: device.findObject(By.textContains("History"))
            ?: findOrScrollToFind(By.text("History"))

        if (tabElement == null) {
            val alreadyOnHistory = device.findObject(By.text("Deleted Calls")) != null
                || device.findObject(By.textContains("Deleted Calls")) != null
            if (alreadyOnHistory) return HistoryRobot()

            val isOnDetailScreen = device.findObject(By.text("Cleanup Interval")) != null
                || device.findObject(By.text("CHECK FREQUENCY")) != null
                || device.findObject(By.textContains("Enter phone number")) != null

            if (isOnDetailScreen) {
                device.pressBack()
                Thread.sleep(800)
            } else {
                NavigationRobot.launchApp(device)
            }

            tabElement = device.wait(Until.findObject(By.text("History")), 3000)
                ?: device.wait(Until.findObject(By.desc("History")), 3000)
                ?: device.findObject(By.textContains("History"))
                ?: findOrScrollToFind(By.text("History"))
        }

        assertNotNull("History navigation tab should be present", tabElement)
        try {
            tabElement?.click()
        } catch (_: Exception) {
            val retryTab = device.findObject(By.text("History"))
                ?: device.findObject(By.desc("History"))
            retryTab?.click()
        }
        Thread.sleep(800)
        return HistoryRobot()
    }

    fun pressBack(): NavigationRobot {
        device.pressBack()
        return this
    }

    /**
     * Finds an element matching the given selector, checking the viewport first, then scrolling native scrollables.
     */
    fun findOrScrollToFind(selector: BySelector, maxSwipes: Int = 5): UiObject2? {
        handlePermissionDialogs(device)
        var found = device.wait(Until.findObject(selector), 1000)
            ?: device.findObject(selector)
        if (found != null) return found

        val centerX = device.displayWidth / 2
        val startY = (device.displayHeight * 0.75).toInt()
        val endY = (device.displayHeight * 0.25).toInt()

        // 1. Scroll Down incrementally
        for (i in 0 until maxSwipes) {
            device.swipe(centerX, startY, centerX, endY, 30)
            Thread.sleep(600)
            found = device.wait(Until.findObject(selector), 1000)
                ?: device.findObject(selector)
            if (found != null) return found
        }

        // 2. Scroll Back Up incrementally
        for (i in 0 until (maxSwipes + 1)) {
            device.swipe(centerX, endY, centerX, startY, 30)
            Thread.sleep(600)
            found = device.wait(Until.findObject(selector), 1000)
                ?: device.findObject(selector)
            if (found != null) return found
        }

        return null
    }

    companion object {
        fun grantAppPermissions(device: UiDevice) {
            val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
            val packageName = targetContext.packageName
            try {
                device.executeShellCommand("pm grant $packageName android.permission.READ_CALL_LOG")
                device.executeShellCommand("pm grant $packageName android.permission.WRITE_CALL_LOG")
                device.executeShellCommand("pm grant $packageName android.permission.POST_NOTIFICATIONS")
            } catch (_: Exception) {}
        }

        fun resetTrialAccess(context: Context) {
            try {
                val prefs = SecurePreferencesManager(context)
                prefs.setSubscribed(true)
            } catch (_: Exception) {}
        }

        fun handlePermissionDialogs(device: UiDevice) {
            try {
                // Dismiss system permission dialog if any
                val allowBtn = device.findObject(By.text("Allow"))
                    ?: device.findObject(By.text("While using the app"))
                    ?: device.findObject(By.textContains("ALLOW"))
                allowBtn?.click()

                // Dismiss in-app permission dialog if any ("Permissions Required")
                val cancelBtn = device.findObject(By.text("Cancel"))
                if (device.findObject(By.textContains("Permissions Required")) != null) {
                    cancelBtn?.click()
                }
            } catch (_: Exception) {}
        }

        fun launchApp(device: UiDevice): HomeRobot {
            val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
            resetTrialAccess(targetContext)
            grantAppPermissions(device)

            val packageName = targetContext.packageName
            val intent = targetContext.packageManager.getLaunchIntentForPackage(packageName)
                ?: targetContext.packageManager.getLaunchIntentForPackage("com.bellogatecaliphate.calltidy")
                ?: targetContext.packageManager.getLaunchIntentForPackage("com.bellogatecaliphate.calltidy.development")

            intent?.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
            targetContext.startActivity(intent)

            device.wait(Until.hasObject(By.pkg(packageName)), 10000)
            handlePermissionDialogs(device)
            Thread.sleep(1500)
            handlePermissionDialogs(device)
            return HomeRobot().verifyHomeScreenLoaded()
        }
    }
}
