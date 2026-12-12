package com.bellogatecaliphate.calltidy

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bellogatecaliphate.calltidy.domain.security.SecurePreferencesManager
import com.bellogatecaliphate.calltidy.feature.main.MainScreen
import com.bellogatecaliphate.calltidy.ui.theme.CallTidyTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var securePreferencesManager: SecurePreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (securePreferencesManager.isAutomaticCleanupEnabled()) {
            com.bellogatecaliphate.calltidy.service.CallMonitorService.start(this)
        }

        if (securePreferencesManager.isDailyNotificationEnabled()) {
            com.bellogatecaliphate.calltidy.receiver.DailySummaryScheduler.scheduleDailySummary(this)
            com.bellogatecaliphate.calltidy.receiver.MorningReminderScheduler.scheduleMorningReminder(this)
        }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        setContent {
            CallTidyTheme {
                MainScreen(
                    onToggleService = { enabled ->
                        if (enabled) {
                            com.bellogatecaliphate.calltidy.service.CallMonitorService.start(this)
                        } else {
                            com.bellogatecaliphate.calltidy.service.CallMonitorService.stop(this)
                        }
                    },
                    onToggleDailyNotification = { enabled ->
                        if (enabled) {
                            com.bellogatecaliphate.calltidy.receiver.DailySummaryScheduler.scheduleDailySummary(this)
                            com.bellogatecaliphate.calltidy.receiver.MorningReminderScheduler.scheduleMorningReminder(this)
                        } else {
                            com.bellogatecaliphate.calltidy.receiver.DailySummaryScheduler.cancelDailySummary(this)
                            com.bellogatecaliphate.calltidy.receiver.MorningReminderScheduler.cancelMorningReminder(this)
                        }
                    }
                )
            }
        }
    }
}
