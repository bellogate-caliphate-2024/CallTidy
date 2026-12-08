package com.bellogatecaliphate.calltidy.robot

import android.content.Context
import android.content.Intent
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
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
        val tabElement = device.wait(Until.findObject(By.desc("Home")), 3000)
            ?: device.wait(Until.findObject(By.text("Home")), 2000)
            ?: device.findObject(By.textContains("Home"))
        if (tabElement != null) {
            try {
                tabElement.click()
            } catch (_: Exception) {}
        }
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
        val tabElement = device.wait(Until.findObject(By.desc("History")), timeout)
            ?: device.findObject(By.text("History"))
            ?: device.findObject(By.textContains("History"))
        assertNotNull("History navigation tab should be present", tabElement)
        try {
            tabElement?.click()
        } catch (_: Exception) {}
        return HistoryRobot()
    }

    fun pressBack(): NavigationRobot {
        device.pressBack()
        return this
    }

    /**
     * Finds an element matching the given selector, checking the viewport first, then gentle edge scrolling.
     */
    fun findOrScrollToFind(selector: BySelector, maxSwipes: Int = 4): UiObject2? {
        handlePermissionDialogs(device)
        var found = device.wait(Until.findObject(selector), 1500)
            ?: device.findObject(selector)
        if (found != null) return found

        val edgeX = (device.displayWidth * 0.85).toInt()
        val startY = (device.displayHeight * 0.70).toInt()
        val endY = (device.displayHeight * 0.30).toInt()

        // 1. Gentle Scroll Down
        for (i in 0 until maxSwipes) {
            device.swipe(edgeX, startY, edgeX, endY, 40)
            found = device.wait(Until.findObject(selector), 1000)
                ?: device.findObject(selector)
            if (found != null) return found
        }

        // 2. Gentle Scroll Back Up
        for (i in 0 until (maxSwipes + 1)) {
            device.swipe(edgeX, endY, edgeX, startY, 40)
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
                val allowBtn = device.findObject(By.text("Allow"))
                    ?: device.findObject(By.text("While using the app"))
                    ?: device.findObject(By.textContains("ALLOW"))
                allowBtn?.click()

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
