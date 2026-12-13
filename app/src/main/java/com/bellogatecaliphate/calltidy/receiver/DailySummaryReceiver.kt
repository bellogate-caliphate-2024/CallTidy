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
import com.bellogatecaliphate.calltidy.domain.usecase.GetDeletedCallsUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetSubscriptionStateUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@AndroidEntryPoint
class DailySummaryReceiver : BroadcastReceiver() {

    @Inject lateinit var getDeletedCallsUseCase: GetDeletedCallsUseCase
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
                    val startOfDayMs = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis

                    val allDeleted = getDeletedCallsUseCase().first()
                    val todayCount = allDeleted.count { it.deletedAt >= startOfDayMs }

                    showDailySummaryNotification(context, todayCount)
                }
            } catch (_: Exception) {
            } finally {
                // Re-schedule alarm for 8:00 PM tomorrow
                DailySummaryScheduler.scheduleDailySummary(context)
                pendingResult.finish()
            }
        }
    }

    private fun showDailySummaryNotification(context: Context, todayCount: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_daily_summary_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_daily_summary_channel_desc)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1004,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (todayCount > 0) {
            context.getString(R.string.notification_daily_summary_title)
        } else {
            context.getString(R.string.notification_daily_summary_title_active)
        }

        val body = when {
            todayCount > 1 -> context.getString(R.string.notification_daily_summary_body_plural, todayCount)
            todayCount == 1 -> context.getString(R.string.notification_daily_summary_body_singular)
            else -> context.getString(R.string.notification_daily_summary_body_zero)
        }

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
        const val CHANNEL_ID = "calltidy_daily_summary_channel"
        const val NOTIFICATION_ID = 1002
    }
}
