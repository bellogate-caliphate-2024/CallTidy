package com.bellogatecaliphate.calltidy.feature.rules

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
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bellogatecaliphate.calltidy.core.model.MatchType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNumberScreen(
    onNavigateBack: () -> Unit,
    viewModel: RulesViewModel
) {
    val context = LocalContext.current
    var numberText by remember { mutableStateOf("") }
    var selectedMatchType by remember { mutableStateOf(MatchType.EXACT) }

    val digitCount = numberText.count { it.isDigit() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FB))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack, modifier = Modifier.offset(x = (-12).dp)) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.Black)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Add Number",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Choose which call records CallLogFence should remove.",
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
                    text = "Phone Number or Digits",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
                Text(
                    text = "$digitCount digits",
                    fontSize = 14.sp,
                    color = Color(0xFF6C757D)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = numberText,
                onValueChange = { numberText = it },
                placeholder = { Text("Enter phone number or digits", color = Color(0xFF9CA3AF)) },
                leadingIcon = {
                    Icon(
                        Icons.Outlined.GridView,
                        contentDescription = null,
                        tint = Color(0xFF6C757D),
                        modifier = Modifier.size(20.dp)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(20.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color(0xFF003366),
                    unfocusedBorderColor = Color(0xFFE5E7EB)
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Info,
                    contentDescription = null,
                    tint = Color(0xFF6C757D),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Enter the full number or the digits you want to match.",
                    fontSize = 12.sp,
                    color = Color(0xFF6C757D)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Match Type",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(14.dp))

            MatchTypeCard(
                title = "Exact Number",
                badge = "Default",
                description = "Match the complete phone number.",
                example = "Example: 08012345678",
                isSelected = selectedMatchType == MatchType.EXACT,
                onClick = { selectedMatchType = MatchType.EXACT }
            )

            Spacer(modifier = Modifier.height(12.dp))

            MatchTypeCard(
                title = "Starts With",
                badge = null,
                description = "Match numbers beginning with these digits.",
                example = "Example: 080 ...",
                isSelected = selectedMatchType == MatchType.STARTS_WITH,
                onClick = { selectedMatchType = MatchType.STARTS_WITH }
            )

            Spacer(modifier = Modifier.height(12.dp))

            MatchTypeCard(
                title = "Ends With",
                badge = null,
                description = "Match numbers ending with these digits.",
                example = "Example: ... 5678",
                isSelected = selectedMatchType == MatchType.ENDS_WITH,
                onClick = { selectedMatchType = MatchType.ENDS_WITH }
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
                                Icons.Outlined.Lightbulb,
                                contentDescription = null,
                                tint = Color(0xFF003366),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "HOW MATCHING WORKS",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFF003366)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val explanation = when (selectedMatchType) {
                            MatchType.EXACT -> "Only call records matching the complete number will be selected."
                            MatchType.STARTS_WITH -> "Call records starting with these digits will be selected."
                            MatchType.ENDS_WITH -> "Call records ending with these digits will be selected."
                        }
                        Text(
                            text = explanation,
                            fontSize = 13.sp,
                            color = Color(0xFF495057),
                            lineHeight = 18.sp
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
                        if (numberText.isNotBlank()) {
                            viewModel.addRule(numberText, selectedMatchType) {
                                Toast.makeText(context, "Number saved successfully", Toast.LENGTH_SHORT).show()
                                onNavigateBack()
                            }
                        } else {
                            Toast.makeText(context, "Please enter a valid number or digits", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF003366))
                ) {
                    Text(text = "+ Save Number", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = onNavigateBack,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(text = "Cancel", fontSize = 16.sp, color = Color(0xFF6C757D), fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun MatchTypeCard(
    title: String,
    badge: String?,
    description: String,
    example: String,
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
                    if (badge != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFE0EEFC)
                        ) {
                            Text(
                                text = badge,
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
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFF1F3F5)
                ) {
                    Text(
                        text = example,
                        fontSize = 12.sp,
                        color = Color(0xFF495057),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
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
