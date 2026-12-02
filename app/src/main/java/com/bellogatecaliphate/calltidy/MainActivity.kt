package com.bellogatecaliphate.calltidy

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bellogatecaliphate.calltidy.feature.history.HistoryScreen
import com.bellogatecaliphate.calltidy.feature.history.HistoryViewModel
import com.bellogatecaliphate.calltidy.feature.rules.AddNumberScreen
import com.bellogatecaliphate.calltidy.feature.rules.ManageRulesScreen
import com.bellogatecaliphate.calltidy.feature.rules.RulesViewModel
import com.bellogatecaliphate.calltidy.feature.tidy.CleanupIntervalScreen
import com.bellogatecaliphate.calltidy.feature.tidy.HomeScreen
import com.bellogatecaliphate.calltidy.feature.tidy.HomeViewModel
import com.bellogatecaliphate.calltidy.ui.theme.CallTidyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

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
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val showBottomBar = currentRoute in listOf("home", "numbers", "history")

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent,
                        bottomBar = {
                            if (showBottomBar) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 16.dp)
                                        .height(72.dp),
                                    shape = RoundedCornerShape(36.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    shadowElevation = 4.dp
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Home Tab
                                        NavItem(
                                            label = stringResource(R.string.nav_home),
                                            icon = {
                                                Icon(
                                                    Icons.Outlined.Shield,
                                                    contentDescription = stringResource(R.string.nav_home),
                                                    tint = if (currentRoute == "home") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            },
                                            isSelected = currentRoute == "home",
                                            onClick = {
                                                navController.navigate("home") {
                                                    popUpTo("home") { inclusive = true }
                                                }
                                            }
                                        )

                                        // Numbers Tab
                                        NavItem(
                                            label = stringResource(R.string.nav_numbers),
                                            icon = {
                                                Icon(
                                                    Icons.Outlined.Block,
                                                    contentDescription = stringResource(R.string.nav_numbers),
                                                    tint = if (currentRoute == "numbers") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            },
                                            isSelected = currentRoute == "numbers",
                                            onClick = {
                                                navController.navigate("numbers") {
                                                    popUpTo("home")
                                                }
                                            }
                                        )

                                        // History Tab
                                        NavItem(
                                            label = stringResource(R.string.nav_history),
                                            icon = {
                                                Icon(
                                                    Icons.Outlined.Schedule,
                                                    contentDescription = stringResource(R.string.nav_history),
                                                    tint = if (currentRoute == "history") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            },
                                            isSelected = currentRoute == "history",
                                            onClick = {
                                                navController.navigate("history") {
                                                    popUpTo("home")
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = "home",
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable("home") {
                                HomeScreen(
                                    onNavigateToAddNumber = { navController.navigate("add_number") },
                                    onNavigateToManageRules = {
                                        navController.navigate("numbers")
                                    },
                                    onNavigateToInterval = { navController.navigate("interval") },
                                    viewModel = homeViewModel
                                )
                            }
                            composable("numbers") {
                                ManageRulesScreen(
                                    onNavigateToAddNumber = { navController.navigate("add_number") },
                                    viewModel = rulesViewModel
                                )
                            }
                            composable("history") {
                                HistoryScreen(
                                    viewModel = historyViewModel
                                )
                            }
                            composable("add_number") {
                                AddNumberScreen(
                                    onNavigateBack = { navController.popBackStack() },
                                    viewModel = rulesViewModel
                                )
                            }
                            composable("interval") {
                                val state = homeViewModel.uiState.collectAsState().value
                                CleanupIntervalScreen(
                                    currentIntervalMinutes = state.cleanupIntervalMinutes,
                                    onNavigateBack = { navController.popBackStack() },
                                    onSaveInterval = { minutes ->
                                        homeViewModel.setCleanupInterval(minutes)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NavItem(
    label: String,
    icon: @Composable () -> Unit,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
            modifier = Modifier.height(32.dp)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
