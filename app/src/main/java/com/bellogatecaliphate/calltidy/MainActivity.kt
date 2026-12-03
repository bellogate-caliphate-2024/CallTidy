package com.bellogatecaliphate.calltidy

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.bellogatecaliphate.calltidy.feature.history.HistoryViewModel
import com.bellogatecaliphate.calltidy.feature.home.HomeViewModel
import com.bellogatecaliphate.calltidy.feature.main.MainScreen
import com.bellogatecaliphate.calltidy.feature.main.MainViewModel
import com.bellogatecaliphate.calltidy.feature.rules.RulesViewModel
import com.bellogatecaliphate.calltidy.ui.theme.CallTidyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()
    private val homeViewModel: HomeViewModel by viewModels()
    private val rulesViewModel: RulesViewModel by viewModels()
    private val historyViewModel: HistoryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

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
                    mainViewModel = mainViewModel,
                    homeViewModel = homeViewModel,
                    rulesViewModel = rulesViewModel,
                    historyViewModel = historyViewModel
                )
            }
        }
    }
}
