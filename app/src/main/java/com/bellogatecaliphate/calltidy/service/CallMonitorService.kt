package com.bellogatecaliphate.calltidy.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.provider.CallLog
import android.telephony.PhoneStateListener
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import androidx.core.app.NotificationCompat
import com.bellogatecaliphate.calltidy.R
import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import com.bellogatecaliphate.calltidy.domain.usecase.GetRulesUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.GetSubscriptionStateUseCase
import com.bellogatecaliphate.calltidy.domain.usecase.PerformCleanupUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@AndroidEntryPoint
class CallMonitorService : Service() {

    @Inject lateinit var getRulesUseCase: GetRulesUseCase
    @Inject lateinit var performCleanupUseCase: PerformCleanupUseCase
    @Inject lateinit var getSubscriptionStateUseCase: GetSubscriptionStateUseCase
    @Inject lateinit var securePreferencesManager: SecurePreferencesManager

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var telephonyManager: TelephonyManager? = null
    private var telephonyCallback: Any? = null
    private var callLogObserver: ContentObserver? = null
    private var periodicJob: Job? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForegroundServiceWithNotification()
        registerAfterCallListener()
        registerCallLogContentObserver()
        startPeriodicCheckLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundServiceWithNotification()
        triggerCleanup()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        if (securePreferencesManager.isAutomaticCleanupEnabled()) {
            val restartIntent = Intent(applicationContext, CallMonitorService::class.java)
            val pendingIntent = PendingIntent.getService(
                applicationContext,
                1002,
                restartIntent,
                PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
            )
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            alarmManager?.set(
                AlarmManager.ELAPSED_REALTIME,
                SystemClock.elapsedRealtime() + 1000,
                pendingIntent
            )
        }
    }

    override fun onDestroy() {
        periodicJob?.cancel()
        unregisterAfterCallListener()
        unregisterCallLogContentObserver()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startForegroundServiceWithNotification() {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(R.mipmap.app_logo)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun startPeriodicCheckLoop() {
        periodicJob?.cancel()
        periodicJob = serviceScope.launch {
            while (isActive) {
                delay(60_000L)
                triggerCleanup()
            }
        }
    }

    private fun registerCallLogContentObserver() {
        callLogObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                super.onChange(selfChange)
                triggerCleanup()
            }
        }
        try {
            contentResolver.registerContentObserver(
                CallLog.Calls.CONTENT_URI,
                true,
                callLogObserver!!
            )
        } catch (_: Exception) {}
    }

    private fun unregisterCallLogContentObserver() {
        try {
            callLogObserver?.let { contentResolver.unregisterContentObserver(it) }
        } catch (_: Exception) {}
    }

    private fun registerAfterCallListener() {
        telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val callback = object : TelephonyCallback(), TelephonyCallback.CallStateListener {
                override fun onCallStateChanged(state: Int) {
                    if (state == TelephonyManager.CALL_STATE_IDLE) {
                        triggerCleanup()
                    }
                }
            }
            telephonyCallback = callback
            try {
                telephonyManager?.registerTelephonyCallback(mainExecutor, callback)
            } catch (_: Exception) {}
        } else {
            @Suppress("DEPRECATION")
            val listener = object : PhoneStateListener() {
                @Deprecated("Deprecated in Java")
                override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                    if (state == TelephonyManager.CALL_STATE_IDLE) {
                        triggerCleanup()
                    }
                }
            }
            telephonyCallback = listener
            try {
                @Suppress("DEPRECATION")
                telephonyManager?.listen(listener, PhoneStateListener.LISTEN_CALL_STATE)
            } catch (_: Exception) {}
        }
    }

    private fun unregisterAfterCallListener() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (telephonyCallback as? TelephonyCallback)?.let {
                    telephonyManager?.unregisterTelephonyCallback(it)
                }
            } else {
                (telephonyCallback as? PhoneStateListener)?.let {
                    @Suppress("DEPRECATION")
                    telephonyManager?.listen(it, PhoneStateListener.LISTEN_NONE)
                }
            }
        } catch (_: Exception) {}
    }

    private fun triggerCleanup() {
        serviceScope.launch {
            try {
                val subState = getSubscriptionStateUseCase().first()
                if (subState.hasAccess) {
                    val rules = getRulesUseCase().first()
                    if (rules.isNotEmpty()) {
                        val intervalMinutes = securePreferencesManager.getCleanupIntervalMinutes()
                        val now = System.currentTimeMillis()

                        if (intervalMinutes == 0) {
                            // Instant Cleanup mode
                            performCleanupUseCase(rules)
                            securePreferencesManager.setLastCleanupTimestampMs(now)
                        } else {
                            // Interval Cleanup mode (5m, 10m, 30m, 60m)
                            val lastTime = securePreferencesManager.getLastCleanupTimestampMs()
                            val intervalMs = intervalMinutes * 60 * 1000L

                            if (now - lastTime >= intervalMs) {
                                performCleanupUseCase(rules)
                                securePreferencesManager.setLastCleanupTimestampMs(now)
                            }
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = getString(R.string.notification_channel_desc)
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "calltidy_monitor_channel"
        const val NOTIFICATION_ID = 1001

        fun start(context: Context) {
            val intent = Intent(context, CallMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, CallMonitorService::class.java)
            context.stopService(intent)
        }
    }
}
