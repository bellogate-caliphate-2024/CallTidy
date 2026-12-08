package com.bellogatecaliphate.calltidy.feature.main

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.LocalActivity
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bellogatecaliphate.calltidy.core.model.SubscriptionState
import com.bellogatecaliphate.calltidy.feature.history.HistoryScreen
import com.bellogatecaliphate.calltidy.feature.home.CleanupIntervalScreen
import com.bellogatecaliphate.calltidy.feature.home.HomeScreen
import com.bellogatecaliphate.calltidy.feature.home.HomeViewModel
import com.bellogatecaliphate.calltidy.feature.home.paywall.PaywallScreen
import com.bellogatecaliphate.calltidy.feature.home.settings.SettingsScreen
import com.bellogatecaliphate.calltidy.feature.rules.AddNumberScreen
import com.bellogatecaliphate.calltidy.feature.rules.ManageRulesScreen

@Composable
fun MainScreen(
    onToggleService: (Boolean) -> Unit = {},
    onToggleDailyNotification: (Boolean) -> Unit = {},
    mainViewModel: MainViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val hasRules by mainViewModel.hasRules.collectAsState()
    val subscriptionState by mainViewModel.subscriptionState.collectAsState()

    MainScreenContent(
        hasRules = hasRules,
        subscriptionState = subscriptionState,
        homeViewModel = homeViewModel,
        onToggleService = onToggleService,
        onToggleDailyNotification = onToggleDailyNotification,
        onLaunchBilling = mainViewModel::launchBillingFlow,
        onRestorePurchases = mainViewModel::restorePurchases
    )
}

@Composable
fun MainScreenContent(
    hasRules: Boolean,
    subscriptionState: SubscriptionState,
    homeViewModel: HomeViewModel = hiltViewModel(),
    onToggleService: (Boolean) -> Unit = {},
    onToggleDailyNotification: (Boolean) -> Unit = {},
    onLaunchBilling: (Activity) -> Unit = {},
    onRestorePurchases: () -> Unit = {}
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = subscriptionState.hasAccess && hasRules && currentRoute in listOf("home", "numbers", "history")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val activity = LocalActivity.current
        if (!subscriptionState.hasAccess) {
            // App Access Gatekeeper: Trial Expired & Not Subscribed
            PaywallScreen(
                trialDaysRemaining = 0,
                formattedPrice = subscriptionState.formattedPrice,
                onNavigateBack = null,
                onSubscribeClick = {
                    activity?.let { onLaunchBilling(it) }
                },
                onRestorePurchasesClick = onRestorePurchases
            )
        } else {
            // Normal Access: Active Trial or Active Subscription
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
                            onNavigateToManageRules = { navController.navigate("numbers") },
                            onNavigateToInterval = { navController.navigate("interval") },
                            onNavigateToPaywall = { navController.navigate("paywall") },
                            onNavigateToSettings = { navController.navigate("settings") },
                            onToggleService = onToggleService,
                            viewModel = homeViewModel
                        )
                    }
                    composable("numbers") {
                        ManageRulesScreen(
                            onNavigateToAddNumber = { navController.navigate("add_number") }
                        )
                    }
                    composable("history") {
                        HistoryScreen()
                    }
                    composable("add_number") {
                        AddNumberScreen(
                            onNavigateBack = { navController.popBackStack() }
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
                    composable("paywall") {
                        PaywallScreen(
                            trialDaysRemaining = subscriptionState.trialDaysRemaining,
                            formattedPrice = subscriptionState.formattedPrice,
                            onNavigateBack = { navController.popBackStack() },
                            onSubscribeClick = {
                                activity?.let { onLaunchBilling(it) }
                            },
                            onRestorePurchasesClick = onRestorePurchases
                        )
                    }
                    composable("settings") {
                        val context = LocalContext.current
                        val homeState = homeViewModel.uiState.collectAsState().value
                        SettingsScreen(
                            subscriptionState = subscriptionState,
                            isDailyNotificationEnabled = homeState.isDailyNotificationEnabled,
                            onToggleDailyNotification = { enabled ->
                                homeViewModel.setDailyNotificationEnabled(enabled)
                                onToggleDailyNotification(enabled)
                            },
                            onNavigateBack = { navController.popBackStack() },
                            onManagePlanClick = {
                                if (subscriptionState.isSubscribed) {
                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://play.google.com/store/account/subscriptions")
                                    )
                                    context.startActivity(intent)
                                } else {
                                    navController.navigate("paywall")
                                }
                            },
                            onRestorePurchasesClick = onRestorePurchases,
                            onContactSupportClick = {
                                val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:bellogatecaliphate@gmail.com")
                                    putExtra(Intent.EXTRA_SUBJECT, "CallTidy Support Request")
                                }
                                try {
                                    val gmailIntent = Intent(emailIntent).apply {
                                        setPackage("com.google.android.gm")
                                    }
                                    context.startActivity(gmailIntent)
                                } catch (_: Exception) {
                                    try {
                                        context.startActivity(emailIntent)
                                    } catch (_: Exception) {}
                                }
                            }
                        )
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

@Preview(name = "Light Mode - NavItem", showBackground = true)
@Preview(name = "Dark Mode - NavItem", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun NavItemPreview() {
    MaterialTheme {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NavItem(
                label = "Home",
                icon = { Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                isSelected = true,
                onClick = {}
            )
            NavItem(
                label = "Numbers",
                icon = { Icon(Icons.Outlined.Block, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                isSelected = false,
                onClick = {}
            )
        }
    }
}
