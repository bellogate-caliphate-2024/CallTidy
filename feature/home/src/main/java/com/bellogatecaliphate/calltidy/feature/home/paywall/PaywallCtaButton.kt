package com.bellogatecaliphate.calltidy.feature.home.paywall

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bellogatecaliphate.calltidy.feature.home.R

@Composable
fun PaywallCtaButton(
    trialDaysRemaining: Int,
    formattedPrice: String = "₦300",
    onSubscribeClick: () -> Unit,
    onRestorePurchasesClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onSubscribeClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                val buttonText = if (trialDaysRemaining > 0) {
                    stringResource(R.string.paywall_cta_active, formattedPrice)
                } else {
                    stringResource(R.string.paywall_cta_expired, formattedPrice)
                }

                Text(
                    text = buttonText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        if (onRestorePurchasesClick != null) {
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onRestorePurchasesClick) {
                Text(
                    text = stringResource(R.string.paywall_restore_purchases),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Outlined.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.paywall_security_note),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(name = "Light Mode - Active Trial", showBackground = true)
@Preview(name = "Dark Mode - Active Trial", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun PaywallCtaButtonActivePreview() {
    MaterialTheme {
        Surface {
            PaywallCtaButton(
                trialDaysRemaining = 12,
                formattedPrice = "₦300",
                onSubscribeClick = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Preview(name = "Light Mode - Expired Trial", showBackground = true)
@Preview(name = "Dark Mode - Expired Trial", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun PaywallCtaButtonExpiredPreview() {
    MaterialTheme {
        Surface {
            PaywallCtaButton(
                trialDaysRemaining = 0,
                formattedPrice = "₦300",
                onSubscribeClick = {},
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
