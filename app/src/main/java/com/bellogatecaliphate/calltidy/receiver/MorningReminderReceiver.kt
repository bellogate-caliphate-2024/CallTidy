package com.bellogatecaliphate.calltidy.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.bellogatecaliphate.calltidy.MainActivity
import com.bellogatecaliphate.calltidy.R
import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import com.bellogatecaliphate.calltidy.domain.usecase.GetSubscriptionStateUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MorningReminderReceiver : BroadcastReceiver() {

    @Inject lateinit var getSubscriptionStateUseCase: GetSubscriptionStateUseCase
    @Inject lateinit var securePreferencesManager: SecurePreferencesManager

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onReceive(context: Context, intent: Intent) {
        val isNotificationEnabled = securePreferencesManager.isDailyNotificationEnabled()
        val isAutomaticCleanupEnabled = securePreferencesManager.isAutomaticCleanupEnabled()
        val hasSubscriptionAccess = securePreferencesManager.isSubscribed() || securePreferencesManager.calculateTrialDaysRemaining() > 0

        if (!isNotificationEnabled || !isAutomaticCleanupEnabled || !hasSubscriptionAccess) {
            return
        }

        val pendingResult = goAsync()

        scope.launch {
            try {
                val subState = getSubscriptionStateUseCase().first()
                if (subState.hasAccess) {
                    showMorningReminderNotification(context)
                }
            } catch (_: Exception) {
            } finally {
                // Re-schedule alarm for 8:00 AM tomorrow
                MorningReminderScheduler.scheduleMorningReminder(context)
                pendingResult.finish()
            }
        }
    }

    private fun showMorningReminderNotification(context: Context) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_morning_reminder_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_morning_reminder_channel_desc)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1006,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = context.getString(R.string.notification_morning_reminder_title)
        val body = context.getString(R.string.notification_morning_reminder_body)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.app_logo)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "calltidy_morning_reminder_channel"
        const val NOTIFICATION_ID = 1007
    }
}
