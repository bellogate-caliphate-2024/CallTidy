package com.bellogatecaliphate.calltidy.robot

import androidx.test.uiautomator.By
import org.junit.Assert.assertNotNull

enum class CleanupIntervalOption {
    INSTANT,
    EVERY_5_MIN,
    EVERY_10_MIN,
    EVERY_30_MIN,
    EVERY_1_HOUR
}

/**
 * UiAutomator Robot for selecting cleanup intervals in CallTidy.
 */
class CleanupIntervalRobot : NavigationRobot() {

    fun selectInterval(option: CleanupIntervalOption): CleanupIntervalRobot {
        val keyword = when (option) {
            CleanupIntervalOption.INSTANT -> "Instant"
            CleanupIntervalOption.EVERY_5_MIN -> "5 minutes"
            CleanupIntervalOption.EVERY_10_MIN -> "10 minutes"
            CleanupIntervalOption.EVERY_30_MIN -> "30 minutes"
            CleanupIntervalOption.EVERY_1_HOUR -> "1 hour"
        }
        val optionObj = device.findObject(By.textContains(keyword))
            ?: findOrScrollToFind(By.textContains(keyword))
        assertNotNull("Cleanup interval option containing '$keyword' should be present", optionObj)
        try {
            optionObj?.click()
        } catch (_: Exception) {
            val retryObj = device.findObject(By.textContains(keyword))
            retryObj?.click()
        }
        return this
    }

    fun clickSaveInterval(): HomeRobot {
        val saveBtn = findOrScrollToFind(By.text("Save Interval"))
            ?: findOrScrollToFind(By.textContains("Save"))
        assertNotNull("Save Interval button should be present", saveBtn)
        try {
            saveBtn?.click()
        } catch (_: Exception) {
            val retryBtn = device.findObject(By.text("Save Interval"))
                ?: device.findObject(By.textContains("Save"))
            retryBtn?.click()
        }
        Thread.sleep(1000)
        return HomeRobot()
    }

    fun selectAndSaveInterval(option: CleanupIntervalOption): HomeRobot {
        selectInterval(option)
        return clickSaveInterval()
    }

    fun pressBackToTriggerUnsavedDialog(): CleanupIntervalRobot {
        device.pressBack()
        Thread.sleep(500)
        return this
    }

    fun confirmUnsavedChanges(shouldSave: Boolean): HomeRobot {
        val buttonText = if (shouldSave) "Yes" else "No"
        val btn = device.findObject(By.text(buttonText))
            ?: device.findObject(By.textContains(buttonText))
        assertNotNull("Dialog button '$buttonText' should be present", btn)
        btn?.click()
        Thread.sleep(800)
        return HomeRobot()
    }
}
