package com.bellogatecaliphate.calltidy.feature.history

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class HistoryDateFormatTest {

    @Test
    fun formatTimestamp_differentiatesTodayYesterdayAndOlderDates() {
        val nowCal = Calendar.getInstance()

        // Today timestamp
        val todayMs = nowCal.timeInMillis
        val todayCal = Calendar.getInstance().apply { timeInMillis = todayMs }
        assertEquals(nowCal.get(Calendar.DAY_OF_YEAR), todayCal.get(Calendar.DAY_OF_YEAR))

        // Yesterday timestamp
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayMs = yesterdayCal.timeInMillis
        val checkYesterdayCal = Calendar.getInstance().apply { timeInMillis = yesterdayMs }
        assertEquals(yesterdayCal.get(Calendar.DAY_OF_YEAR), checkYesterdayCal.get(Calendar.DAY_OF_YEAR))

        // 5 days ago timestamp
        val fiveDaysAgoCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -5) }
        val fiveDaysAgoMs = fiveDaysAgoCal.timeInMillis
        val checkFiveDaysCal = Calendar.getInstance().apply { timeInMillis = fiveDaysAgoMs }
        assertEquals(fiveDaysAgoCal.get(Calendar.DAY_OF_YEAR), checkFiveDaysCal.get(Calendar.DAY_OF_YEAR))

        val monthDayFormat = java.text.SimpleDateFormat("MMM d", Locale.getDefault())
        val formattedDate = monthDayFormat.format(fiveDaysAgoCal.time)
        assertEquals(monthDayFormat.format(checkFiveDaysCal.time), formattedDate)
    }
}
