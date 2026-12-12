package com.bellogatecaliphate.calltidy.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

import com.bellogatecaliphate.calltidy.receiver.DailySummaryScheduler
import com.bellogatecaliphate.calltidy.receiver.MorningReminderScheduler

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var securePreferencesManager: SecurePreferencesManager

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            if (securePreferencesManager.isSubscribed() || securePreferencesManager.calculateTrialDaysRemaining() > 0) {
                CallMonitorService.start(context)
            }
            if (securePreferencesManager.isDailyNotificationEnabled()) {
                DailySummaryScheduler.scheduleDailySummary(context)
                MorningReminderScheduler.scheduleMorningReminder(context)
            }
        }
    }
}
