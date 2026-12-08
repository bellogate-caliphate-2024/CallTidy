package com.bellogatecaliphate.calltidy.robot

import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull

enum class RuleMatchType {
    EXACT,
    STARTS_WITH,
    ENDS_WITH
}

/**
 * UiAutomator Robot for managing number rules in CallTidy.
 */
class RulesRobot : NavigationRobot() {

    private val defaultTimeout: Long = 5000

    fun clickAddNumber(): RulesRobot {
        // If already on AddNumberScreen (text field visible), return immediately
        val alreadyOnAddScreen = device.findObject(By.clazz("android.widget.EditText")) != null
            || device.findObject(By.textContains("Enter phone number")) != null
        if (alreadyOnAddScreen) {
            return this
        }

        val fabOrButton = findOrScrollToFind(By.desc("Add Number"))
            ?: findOrScrollToFind(By.text("+ Add Your First Number"))
            ?: findOrScrollToFind(By.textContains("Add Your First Number"))
            ?: findOrScrollToFind(By.textContains("Add"))
        assertNotNull("Add Number button or FAB should be present", fabOrButton)
        fabOrButton?.click()
        return this
    }

    fun enterPhoneNumber(number: String): RulesRobot {
        val textField = device.wait(Until.findObject(By.clazz("android.widget.EditText")), defaultTimeout)
            ?: device.findObject(By.textContains("Enter phone number"))
        assertNotNull("Phone number text field should be present", textField)
        textField?.text = number
        return this
    }

    fun selectMatchType(matchType: RuleMatchType): RulesRobot {
        val targetText = when (matchType) {
            RuleMatchType.EXACT -> "Exact Number"
            RuleMatchType.STARTS_WITH -> "Starts With"
            RuleMatchType.ENDS_WITH -> "Ends With"
        }
        val option = findOrScrollToFind(By.text(targetText))
            ?: findOrScrollToFind(By.textContains(targetText))
        assertNotNull("Match type option '$targetText' should be present", option)
        option?.click()
        return this
    }

    fun clickSaveNumber(): RulesRobot {
        val saveBtn = findOrScrollToFind(By.text("+ Save Number"))
            ?: findOrScrollToFind(By.textContains("Save Number"))
            ?: findOrScrollToFind(By.textContains("Save"))
        assertNotNull("Save Number button should be present", saveBtn)
        saveBtn?.click()
        Thread.sleep(1000)
        return this
    }

    /**
     * Helper to perform complete rule creation flow:
     * Click Add -> Enter number -> Select match type -> Save.
     */
    fun addRule(number: String, matchType: RuleMatchType = RuleMatchType.EXACT): RulesRobot {
        clickAddNumber()
        enterPhoneNumber(number)
        selectMatchType(matchType)
        clickSaveNumber()
        return this
    }

    fun deleteRule(number: String): RulesRobot {
        val deleteIcon = findOrScrollToFind(By.desc("Delete Rule"))
        assertNotNull("Delete Rule icon should be present for rule '$number'", deleteIcon)
        deleteIcon?.click()

        // Confirm deletion in dialog
        val confirmBtn = findOrScrollToFind(By.text("Delete"))
        assertNotNull("Confirm Delete dialog button should be present", confirmBtn)
        confirmBtn?.click()
        return this
    }

    fun verifyRuleDisplayed(number: String): RulesRobot {
        val ruleObj = findOrScrollToFind(By.textContains(number))
        assertNotNull("Rule matching '$number' should be displayed", ruleObj)
        return this
    }

    fun verifyRuleNotDisplayed(number: String): RulesRobot {
        val ruleObj = device.findObject(By.text(number))
        assertNull("Rule matching '$number' should not be displayed", ruleObj)
        return this
    }

    fun verifySavedRulesHeaderDisplayed(): RulesRobot {
        val headerObj = findOrScrollToFind(By.textContains("SAVED NUMBER RULES"))
            ?: findOrScrollToFind(By.textContains("NUMBER RULES"))
        assertNotNull("Saved number rules header should be displayed", headerObj)
        return this
    }
}
