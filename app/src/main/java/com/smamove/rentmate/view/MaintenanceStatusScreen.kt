package com.smamove.rentmate.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Schedule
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
import com.smamove.rentmate.components.AppOutlinedButton
import com.smamove.rentmate.components.AppTopHeader
import com.smamove.rentmate.components.StatusBadge
import com.smamove.rentmate.model.MaintenanceRequest
import com.smamove.rentmate.model.UserRole
import com.smamove.rentmate.utils.AppColors

@Composable
fun MaintenanceStatusScreen(
    request: MaintenanceRequest,
    userRole: UserRole,
    onAdvanceStatus: ((String, String, String) -> Unit)? = null,
    onMessageLandlordClick: () -> Unit,
    onBackClick: () -> Unit,
    onNavigate: (String) -> Unit
) {
    // 4-Step status workflow level (1 to 4)
    val currentLevel = when (request.status.trim()) {
        "Submitted" -> 1
        "Acknowledged" -> 2
        "In Progress", "Repair Scheduled" -> 3
        "Visit & Resolution", "Completed" -> 4
        else -> 1
    }

    val nextStatus = when (currentLevel) {
        1 -> "Acknowledged"
        2 -> "Repair Scheduled"
        3 -> "Completed"
        else -> null
    }

    Scaffold(
        containerColor = Color.White,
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
            AppTopHeader(onBackClick = onBackClick)

            Spacer(modifier = Modifier.height(8.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Request Status",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${request.id} · Priority: ${request.priority}",
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Card info
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, AppColors.BorderLight)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = request.title,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.TextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${request.category} · ${request.date}",
                                    fontSize = 13.sp,
                                    color = AppColors.TextSecondary
                                )
                            }
                            StatusBadge(status = request.status)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = request.description,
                            fontSize = 14.sp,
                            color = AppColors.TextSecondary,
                            lineHeight = 20.sp
                        )

                        if (request.note.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFEFFDF5),
                                border = BorderStroke(1.dp, AppColors.LightGreenBorder)
                            ) {
                                Text(
                                    text = "Latest Update: ${request.note}",
                                    fontSize = 12.sp,
                                    color = AppColors.PrimaryGreen,
                                    modifier = Modifier.padding(10.dp),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "Request timeline",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Timeline Step 1: Submitted
                TimelineItem(
                    isCompleted = currentLevel >= 1,
                    title = "1. Request submitted",
                    time = request.date,
                    desc = "Issue details submitted by tenant.",
                    showLine = true
                )

                // Timeline Step 2: Acknowledged
                TimelineItem(
                    isCompleted = currentLevel >= 2,
                    title = "2. Request acknowledged",
                    time = if (currentLevel >= 2) "Reviewed" else "Pending review",
                    desc = if (currentLevel >= 2) "Landlord has acknowledged and is coordinating technician." else "Awaiting landlord review.",
                    showLine = true
                )

                // Timeline Step 3: Repair Scheduled
                TimelineItem(
                    isCompleted = currentLevel >= 3,
                    title = "3. Repair scheduled",
                    time = if (currentLevel >= 3) "Service confirmed" else "Upcoming",
                    desc = if (currentLevel >= 3) (request.note.ifBlank { "Service technician appointment arranged." }) else "Technician appointment pending schedule.",
                    showLine = true
                )

                // Timeline Step 4: Visit & Resolution
                TimelineItem(
                    isCompleted = currentLevel >= 4,
                    title = "4. Visit & resolution",
                    time = if (currentLevel >= 4) "Completed" else "Upcoming",
                    desc = if (currentLevel >= 4) "Issue verified and marked resolved." else "Final inspection and resolution.",
                    showLine = false
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Landlord Advance Status Action
                if (userRole == UserRole.LANDLORD && nextStatus != null && onAdvanceStatus != null) {
                    AppButton(
                        text = "Advance Status to $nextStatus",
                        onClick = {
                            val defaultNote = "Status advanced to $nextStatus by landlord."
                            onAdvanceStatus(request.id, nextStatus, defaultNote)
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                AppOutlinedButton(
                    text = if (userRole == UserRole.TENANT) "Message Landlord" else "Message Tenant",
                    icon = Icons.Outlined.ChatBubbleOutline,
                    onClick = onMessageLandlordClick
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun TimelineItem(
    isCompleted: Boolean,
    title: String,
    time: String,
    desc: String,
    showLine: Boolean
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (isCompleted) Color(0xFFEFFDF5) else AppColors.InputBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Outlined.Check else Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = if (isCompleted) AppColors.PrimaryGreen else AppColors.TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }

            if (showLine) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(50.dp)
                        .background(if (isCompleted) AppColors.PrimaryGreen else AppColors.BorderLight)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.padding(bottom = if (showLine) 16.dp else 0.dp)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = time,
                fontSize = 12.sp,
                color = AppColors.TextMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = desc,
                fontSize = 13.sp,
                color = AppColors.TextSecondary
            )
        }
    }
}
