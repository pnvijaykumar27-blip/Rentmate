package com.smamove.rentmate.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smamove.rentmate.components.AppBottomNavigation
import com.smamove.rentmate.components.AppButton
import com.smamove.rentmate.components.AppTopHeader
import com.smamove.rentmate.components.StatusBadge
import com.smamove.rentmate.model.MaintenanceRequest
import com.smamove.rentmate.model.UserRole
import com.smamove.rentmate.utils.AppColors

@Composable
fun MaintenanceScreen(
    requests: List<MaintenanceRequest>,
    userRole: UserRole,
    onNewRequestClick: () -> Unit,
    onRequestClick: (MaintenanceRequest) -> Unit,
    onNavigate: (String) -> Unit
) {
    val openCount = requests.count { !it.status.equals("Completed", ignoreCase = true) }
    val completedCount = requests.count { it.status.equals("Completed", ignoreCase = true) }

    Scaffold(
        containerColor = AppColors.Background,
        bottomBar = {
            AppBottomNavigation(
                currentRoute = "maintenance",
                userRole = userRole,
                onNavigate = onNavigate
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            AppTopHeader()

            Spacer(modifier = Modifier.height(8.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Maintenance",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Track repairs and live service requests",
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Stats Banner
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = AppColors.Secondary,
                    border = BorderStroke(1.dp, AppColors.MintBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (openCount > 0) AppColors.Primary else AppColors.TextMuted)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$openCount open request(s)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary
                            )
                        }

                        Text(
                            text = "$completedCount resolved",
                            fontSize = 13.sp,
                            color = AppColors.PrimaryDark,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Requests List
                if (requests.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = AppColors.SurfaceLight,
                        border = BorderStroke(1.dp, AppColors.CardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.Secondary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Build,
                                    contentDescription = null,
                                    tint = AppColors.Primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No maintenance requests yet",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Everything in your rental is working smoothly.",
                                fontSize = 13.sp,
                                color = AppColors.TextSecondary
                            )
                        }
                    }
                } else {
                    requests.forEach { req ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .clickable { onRequestClick(req) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shadowElevation = 0.5.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(AppColors.Secondary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = when {
                                                    req.category.contains("Plumb", true) -> Icons.Outlined.WaterDrop
                                                    req.category.contains("Lock", true) || req.category.contains("Door", true) -> Icons.Outlined.VpnKey
                                                    req.category.contains("Elect", true) -> Icons.Outlined.Bolt
                                                    req.category.contains("AC", true) || req.category.contains("Cool", true) -> Icons.Outlined.AcUnit
                                                    else -> Icons.Outlined.Build
                                                },
                                                contentDescription = null,
                                                tint = AppColors.Primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Text(
                                                text = req.title,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AppColors.TextPrimary
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${req.category} · Priority: ${req.priority}",
                                                fontSize = 12.sp,
                                                color = AppColors.TextSecondary
                                            )
                                        }
                                    }

                                    StatusBadge(status = req.status)
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = req.description,
                                    fontSize = 13.sp,
                                    color = AppColors.TextSecondary,
                                    maxLines = 2,
                                    lineHeight = 18.sp
                                )

                                if (req.note.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = AppColors.Secondary,
                                        border = BorderStroke(1.dp, AppColors.MintBorder)
                                    ) {
                                        Text(
                                            text = "Note: ${req.note}",
                                            fontSize = 11.sp,
                                            color = AppColors.PrimaryDark,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = req.id,
                                        fontSize = 11.sp,
                                        color = AppColors.TextMuted,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = req.date,
                                        fontSize = 11.sp,
                                        color = AppColors.TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (userRole == UserRole.TENANT) {
                    AppButton(
                        text = "New Maintenance Request",
                        icon = Icons.Outlined.Add,
                        onClick = onNewRequestClick
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
