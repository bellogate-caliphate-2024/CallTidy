package com.bellogatecaliphate.calltidy.data.calllog.datasource

import android.content.ContentResolver
import android.content.Context
import android.provider.CallLog
import com.bellogatecaliphate.calltidy.core.model.DeletedCallRecord
import com.bellogatecaliphate.calltidy.core.model.MatchType
import com.bellogatecaliphate.calltidy.core.model.SpamRule
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

open class CallLogDataSource @Inject constructor(
    @ApplicationContext private val context: Context?
) {
    open fun cleanCallLogs(rules: List<SpamRule>): List<DeletedCallRecord> {
        val ctx = context ?: return emptyList()
        val contentResolver: ContentResolver = ctx.contentResolver
        val deletedRecords = mutableListOf<DeletedCallRecord>()

        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.NUMBER,
            CallLog.Calls.DATE
        )

        try {
            val cursor = contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                projection,
                null,
                null,
                CallLog.Calls.DATE + " DESC"
            )

            cursor?.use {
                val idIdx = it.getColumnIndex(CallLog.Calls._ID)
                val numIdx = it.getColumnIndex(CallLog.Calls.NUMBER)
                val dateIdx = it.getColumnIndex(CallLog.Calls.DATE)

                while (it.moveToNext()) {
                    val id = it.getLong(idIdx)
                    val number = it.getString(numIdx) ?: continue
                    val date = it.getLong(dateIdx)

                    if (shouldDelete(number, rules)) {
                        // Delete from CallLog ContentProvider
                        val deletedRows = contentResolver.delete(
                            CallLog.Calls.CONTENT_URI,
                            "${CallLog.Calls._ID} = ?",
                            arrayOf(id.toString())
                        )

                        if (deletedRows > 0) {
                            deletedRecords.add(
                                DeletedCallRecord(
                                    number = number,
                                    deletedAt = System.currentTimeMillis(),
                                    callTime = date
                                )
                            )
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return deletedRecords
    }

    private fun shouldDelete(phoneNumber: String, rules: List<SpamRule>): Boolean {
        for (rule in rules) {
            when (rule.matchType) {
                MatchType.EXACT -> {
                    if (phoneNumber == rule.number || phoneNumber.endsWith(rule.number)) {
                        return true
                    }
                }
                MatchType.STARTS_WITH -> {
                    if (phoneNumber.startsWith(rule.number)) {
                        return true
                    }
                }
                MatchType.ENDS_WITH -> {
                    if (phoneNumber.endsWith(rule.number)) {
                        return true
                    }
                }
            }
        }
        return false
    }
}
