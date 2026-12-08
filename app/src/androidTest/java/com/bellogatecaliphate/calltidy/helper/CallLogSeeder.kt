package com.bellogatecaliphate.calltidy.helper

import android.content.ContentValues
import android.content.Context
import android.provider.CallLog
import androidx.test.platform.app.InstrumentationRegistry

/**
 * Helper class for seeding, querying, and purging device call log entries
 * via [android.provider.CallLog.Calls] for end-to-end testing.
 */
class CallLogSeeder(private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext) {

    /**
     * Inserts a call log record into the device system call log.
     */
    fun seedCall(
        number: String,
        type: Int = CallLog.Calls.INCOMING_TYPE,
        durationSeconds: Long = 60,
        timestampMs: Long = System.currentTimeMillis()
    ) {
        val values = ContentValues().apply {
            put(CallLog.Calls.NUMBER, number)
            put(CallLog.Calls.TYPE, type)
            put(CallLog.Calls.DATE, timestampMs)
            put(CallLog.Calls.DURATION, durationSeconds)
            put(CallLog.Calls.NEW, 1)
        }
        context.contentResolver.insert(CallLog.Calls.CONTENT_URI, values)
    }

    /**
     * Seeds multiple call records into the system call log.
     */
    fun seedCalls(numbers: List<String>) {
        numbers.forEachIndexed { index, number ->
            // Slightly offset timestamp for distinct ordering
            seedCall(number = number, timestampMs = System.currentTimeMillis() - (index * 1000L))
        }
    }

    /**
     * Deletes all call log entries matching the given number.
     */
    fun deleteCallsForNumber(number: String): Int {
        return context.contentResolver.delete(
            CallLog.Calls.CONTENT_URI,
            "${CallLog.Calls.NUMBER} = ?",
            arrayOf(number)
        )
    }

    /**
     * Deletes call log entries for a list of numbers.
     */
    fun deleteCallsForNumbers(numbers: List<String>) {
        numbers.forEach { deleteCallsForNumber(it) }
    }

    /**
     * Purges all call logs from the device system call log.
     */
    fun deleteAllCallLogs(): Int {
        return context.contentResolver.delete(
            CallLog.Calls.CONTENT_URI,
            null,
            null
        )
    }

    /**
     * Queries the number of call log records matching a specific phone number.
     */
    fun getCallCountForNumber(number: String): Int {
        val cursor = context.contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            arrayOf(CallLog.Calls._ID),
            "${CallLog.Calls.NUMBER} = ?",
            arrayOf(number),
            null
        )
        val count = cursor?.count ?: 0
        cursor?.close()
        return count
    }

    /**
     * Queries the total number of call log entries currently in the system call log.
     */
    fun getTotalCallCount(): Int {
        val cursor = context.contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            arrayOf(CallLog.Calls._ID),
            null,
            null,
            null
        )
        val count = cursor?.count ?: 0
        cursor?.close()
        return count
    }
}
