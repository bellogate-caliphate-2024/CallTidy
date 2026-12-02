package com.bellogatecaliphate.calltidy.feature.tidy

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CleanupIntervalScreen(
    currentIntervalMinutes: Int,
    onNavigateBack: () -> Unit,
    onSaveInterval: (Int) -> Unit
) {
    val context = LocalContext.current
    var selectedMinutes by remember { mutableStateOf(currentIntervalMinutes) }
    val toastIntervalSaved = stringResource(R.string.toast_interval_saved)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack, modifier = Modifier.offset(x = (-12).dp)) {
                    Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back), tint = Color.Black)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.cleanup_interval_title),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.cleanup_interval_subtitle),
                fontSize = 14.sp,
                color = Color(0xFF6C757D),
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.check_frequency_header),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6C757D)
                )
                Text(
                    text = stringResource(R.string.single_selection),
                    fontSize = 13.sp,
                    color = Color(0xFF003366),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            IntervalOptionCard(
                title = stringResource(R.string.interval_5_min_title),
                description = stringResource(R.string.interval_5_min_desc),
                isCurrent = currentIntervalMinutes == 5,
                isSelected = selectedMinutes == 5,
                onClick = { selectedMinutes = 5 }
            )

            Spacer(modifier = Modifier.height(12.dp))

            IntervalOptionCard(
                title = stringResource(R.string.interval_10_min_title),
                description = stringResource(R.string.interval_10_min_desc),
                isCurrent = currentIntervalMinutes == 10,
                isSelected = selectedMinutes == 10,
                onClick = { selectedMinutes = 10 }
            )

            Spacer(modifier = Modifier.height(12.dp))

            IntervalOptionCard(
                title = stringResource(R.string.interval_30_min_title),
                description = stringResource(R.string.interval_30_min_desc),
                isCurrent = currentIntervalMinutes == 30,
                isSelected = selectedMinutes == 30,
                onClick = { selectedMinutes = 30 }
            )

            Spacer(modifier = Modifier.height(12.dp))

            IntervalOptionCard(
                title = stringResource(R.string.interval_60_min_title),
                description = stringResource(R.string.interval_60_min_desc),
                isCurrent = currentIntervalMinutes == 60,
                isSelected = selectedMinutes == 60,
                onClick = { selectedMinutes = 60 }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4F8)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFDCEBFA),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = Color(0xFF003366),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.how_it_works_header),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF003366)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.how_it_works_body1),
                            fontSize = 13.sp,
                            color = Color(0xFF495057),
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.how_it_works_body2),
                            fontSize = 12.sp,
                            color = Color(0xFF6C757D),
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Surface(
                shape = RoundedCornerShape(32.dp),
                color = Color(0xFFE2EEFC),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        onSaveInterval(selectedMinutes)
                        Toast.makeText(context, toastIntervalSaved, Toast.LENGTH_SHORT).show()
                        onNavigateBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF003366))
                ) {
                    Text(text = stringResource(R.string.save_interval), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = onNavigateBack,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(text = stringResource(R.string.cancel), fontSize = 16.sp, color = Color(0xFF6C757D), fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun IntervalOptionCard(
    title: String,
    description: String,
    isCurrent: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) Color(0xFF003366) else Color(0xFFE5E7EB)
    val borderWidth = if (isSelected) 2.dp else 1.dp

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(borderWidth, borderColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                    if (isCurrent) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFE0EEFC)
                        ) {
                            Text(
                                text = stringResource(R.string.badge_current),
                                fontSize = 11.sp,
                                color = Color(0xFF003366),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = description, fontSize = 13.sp, color = Color(0xFF6C757D))
            }
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = Color(0xFF003366),
                    unselectedColor = Color(0xFFD1D5DB)
                )
            )
        }
    }
}
