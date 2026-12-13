package com.bellogatecaliphate.calltidy.robot

import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull

/**
 * UiAutomator Robot for interacting with the CallTidy History Screen.
 */
class HistoryRobot : NavigationRobot() {

    private val defaultTimeout: Long = 5000

    fun verifyHistoryScreenLoaded(): HistoryRobot {
        val titleObj = device.wait(Until.findObject(By.text("Deleted Calls")), defaultTimeout)
            ?: device.findObject(By.textContains("Deleted Calls"))
        assertNotNull("History screen title 'Deleted Calls' should be displayed", titleObj)
        return this
    }

    fun verifyDeletedCallRecord(number: String): HistoryRobot {
        val recordObj = device.wait(Until.findObject(By.textContains(number)), defaultTimeout)
            ?: findOrScrollToFind(By.textContains(number))
        assertNotNull("History list should contain record for number '$number'", recordObj)
        return this
    }

    fun verifyDeletedCallsCount(expectedCount: Int): HistoryRobot {
        val records = device.findObjects(By.desc("Call Number"))
        val actualCount = if (records.isNotEmpty()) records.size else {
            // Fallback: check count of numbers displayed
            val items = device.findObjects(By.clazz("android.widget.TextView"))
            items.count { it.text != null && (it.text.startsWith("080") || it.text.startsWith("090") || it.text.startsWith("+")) }
        }
        assertEquals("Expected $expectedCount deleted call records in history", expectedCount, actualCount)
        return this
    }

    fun verifyEmptyHistoryDisplayed(): HistoryRobot {
        val emptyObj = device.wait(Until.findObject(By.text("No Deleted Calls Yet")), defaultTimeout)
            ?: device.findObject(By.textContains("No Deleted Calls"))
        assertNotNull("Empty history title 'No Deleted Calls Yet' should be displayed", emptyObj)
        return this
    }

    fun clickClearHistory(): HistoryRobot {
        val clearBtn = device.findObject(By.text("Clear"))
            ?: device.findObject(By.desc("Clear"))
            ?: findOrScrollToFind(By.textContains("Clear"))
        clearBtn?.click()
        Thread.sleep(500)
        val deleteBtn = device.findObject(By.text("Delete"))
            ?: device.findObject(By.textContains("Delete"))
        deleteBtn?.click()
        Thread.sleep(500)
        return this
    }
}
