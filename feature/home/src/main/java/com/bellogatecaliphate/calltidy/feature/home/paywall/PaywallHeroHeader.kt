package com.bellogatecaliphate.calltidy.feature.home.paywall

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Star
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
fun PaywallHeroHeader(
    trialDaysRemaining: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(96.dp)
            ) {}
            Box(modifier = Modifier.size(54.dp), contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(22.dp)
                        .align(Alignment.BottomEnd)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Outlined.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        val titleText = if (trialDaysRemaining > 0) {
            stringResource(R.string.paywall_hero_title)
        } else {
            stringResource(R.string.paywall_hero_title_expired)
        }

        Text(
            text = titleText,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        val subtitleText = if (trialDaysRemaining > 0) {
            stringResource(R.string.paywall_hero_subtitle_active, trialDaysRemaining)
        } else {
            stringResource(R.string.paywall_hero_subtitle_expired)
        }

        Text(
            text = subtitleText,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

@Preview(name = "Light Mode - Active Trial", showBackground = true)
@Preview(name = "Dark Mode - Active Trial", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun PaywallHeroHeaderActivePreview() {
    MaterialTheme {
        Surface {
            PaywallHeroHeader(trialDaysRemaining = 12, modifier = Modifier.padding(16.dp))
        }
    }
}

@Preview(name = "Light Mode - Expired Trial", showBackground = true)
@Preview(name = "Dark Mode - Expired Trial", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun PaywallHeroHeaderExpiredPreview() {
    MaterialTheme {
        Surface {
            PaywallHeroHeader(trialDaysRemaining = 0, modifier = Modifier.padding(16.dp))
        }
    }
}
