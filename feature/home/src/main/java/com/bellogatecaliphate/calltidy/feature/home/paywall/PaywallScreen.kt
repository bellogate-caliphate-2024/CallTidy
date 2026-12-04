package com.bellogatecaliphate.calltidy.feature.home.paywall

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bellogatecaliphate.calltidy.feature.home.R

@Composable
fun PaywallScreen(
    trialDaysRemaining: Int,
    formattedPrice: String = "₦300",
    onNavigateBack: (() -> Unit)? = null,
    onSubscribeClick: () -> Unit,
    onRestorePurchasesClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (onNavigateBack == null) Arrangement.Center else Arrangement.Start
            ) {
                if (onNavigateBack != null) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.offset(x = (-12).dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = stringResource(R.string.paywall_title),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = if (onNavigateBack == null) TextAlign.Center else TextAlign.Start
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            PaywallHeroHeader(trialDaysRemaining = trialDaysRemaining)

            Spacer(modifier = Modifier.height(32.dp))

            PaywallPlanCard(formattedPrice = formattedPrice)

            Spacer(modifier = Modifier.height(36.dp))

            PaywallCtaButton(
                trialDaysRemaining = trialDaysRemaining,
                formattedPrice = formattedPrice,
                onSubscribeClick = onSubscribeClick,
                onRestorePurchasesClick = onRestorePurchasesClick
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(name = "Light Mode - Active Trial", showBackground = true)
@Preview(name = "Dark Mode - Active Trial", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun PaywallScreenActivePreview() {
    MaterialTheme {
        PaywallScreen(
            trialDaysRemaining = 12,
            formattedPrice = "₦300",
            onNavigateBack = {},
            onSubscribeClick = {},
            onRestorePurchasesClick = {}
        )
    }
}

@Preview(name = "Light Mode - Expired Blocking Mode", showBackground = true)
@Preview(name = "Dark Mode - Expired Blocking Mode", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun PaywallScreenExpiredPreview() {
    MaterialTheme {
        PaywallScreen(
            trialDaysRemaining = 0,
            formattedPrice = "₦300",
            onNavigateBack = null,
            onSubscribeClick = {},
            onRestorePurchasesClick = {}
        )
    }
}
