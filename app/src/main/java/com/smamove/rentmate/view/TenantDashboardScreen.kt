package com.smamove.rentmate.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smamove.rentmate.components.AppBottomNavigation
import com.smamove.rentmate.components.AppButton
import com.smamove.rentmate.components.AppTopHeader
import com.smamove.rentmate.data.local.TokenManager
import com.smamove.rentmate.model.MaintenanceRequest
import com.smamove.rentmate.model.QuickActionsConfig
import com.smamove.rentmate.model.RentalPayment
import com.smamove.rentmate.model.User
import com.smamove.rentmate.model.UserRole
import com.smamove.rentmate.utils.AppColors

@Composable
fun TenantDashboardScreen(
    user: User,
    payments: List<RentalPayment> = emptyList(),
    requests: List<MaintenanceRequest> = emptyList(),
    onNavigate: (String) -> Unit
) {
    val pendingPayment = payments.firstOrNull { it.status.equals("Pending", ignoreCase = true) || it.status.equals("Overdue", ignoreCase = true) }
    val isDue = pendingPayment != null
    val isOverdue = pendingPayment?.status?.equals("Overdue", ignoreCase = true) == true
    val activeRequest = requests.firstOrNull { !it.status.equals("Completed", ignoreCase = true) }
    var qaConfig by remember { mutableStateOf(TokenManager.getQuickActionsConfig()) }
    var showConfigDialog by remember { mutableStateOf(false) }

    val statusText = when {
        isOverdue -> "Status: Rent Overdue"
        isDue -> "Status: Payment Due"
        payments.isNotEmpty() -> "Status: Rent Paid"
        else -> "Status: Active"
    }

    val dueDateText = when {
        pendingPayment != null -> pendingPayment.dateOrDue
        payments.isNotEmpty() -> "All caught up"
        else -> "No active payments"
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            AppBottomNavigation(
                currentRoute = "dashboard",
                userRole = UserRole.TENANT,
                onNavigate = onNavigate
            )
        }
    )
    { paddingValues ->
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
                    text = "Good Day,\n${user.name.ifBlank { "Tenant" }}",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                    lineHeight = 34.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Main Residence Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFEFFDF5)
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Home,
                                    contentDescription = null,
                                    tint = AppColors.PrimaryGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = user.propertyName.ifBlank { "Rental Residence" },
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.TextPrimary
                                )
                                Text(
                                    text = user.unitDetails.ifBlank { "Active Lease Unit" },
                                    fontSize = 13.sp,
                                    color = AppColors.TextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Monthly Rent",
                                    fontSize = 12.sp,
                                    color = AppColors.TextSecondary
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = user.monthlyRent.ifBlank { "₹0" },
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AppColors.TextPrimary
                                    )
                                    Text(
                                        text = " / month",
                                        fontSize = 13.sp,
                                        color = AppColors.TextSecondary,
                                        modifier = Modifier.padding(bottom = 3.dp)
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Rent Due Status",
                                    fontSize = 12.sp,
                                    color = AppColors.TextSecondary
                                )
                                Text(
                                    text = dueDateText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOverdue) Color(0xFFB45309) else AppColors.TextPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        if (isOverdue) Color(0xFFB45309) else AppColors.PrimaryGreen,
                                        CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = statusText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isOverdue) Color(0xFFB45309) else AppColors.TextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        AppButton(
                            text = if (isDue) "Pay Rent" else "View Payment History",
                            onClick = {
                                if (isDue) onNavigate("pay_rent") else onNavigate("payments")
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Section: Your rental at a glance
                Text(
                    text = "Your rental at a glance",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlanceCard(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        label = "Rent Status",
                        mainVal = if (isOverdue) "Overdue" else if (isDue) "Due" else if (payments.isNotEmpty()) "Paid" else "No Dues",
                        subText = pendingPayment?.amount ?: user.monthlyRent.ifBlank { "₹0" },
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("payments") }
                    )
                    GlanceCard(
                        icon = Icons.Outlined.Build,
                        label = "Maintenance",
                        mainVal = activeRequest?.status ?: if (requests.isNotEmpty()) "Completed" else "No Issues",
                        subText = activeRequest?.title ?: "${requests.size} total requests",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("maintenance") }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlanceCard(
                        icon = Icons.Outlined.Description,
                        label = "Agreement",
                        mainVal = if (user.leaseEnds.isNotBlank()) "Active" else "None",
                        subText = if (user.leaseEnds.isNotBlank()) "Ends ${user.leaseEnds}" else "No active lease",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("profile") }
                    )
                    GlanceCard(
                        icon = Icons.Outlined.Person,
                        label = "Landlord",
                        mainVal = user.landlordName.ifBlank { "Direct Contact" },
                        subText = if (user.landlordName.isNotBlank()) "Direct Contact" else "Unassigned",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("chat") }
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Optional & Configurable Quick Actions Section Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Quick Actions",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFEFFDF5)
                        ) {
                            Text(
                                text = "Configurable",
                                fontSize = 11.sp,
                                color = AppColors.PrimaryGreen,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    TextButton(
                        onClick = { showConfigDialog = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Customize",
                            tint = AppColors.PrimaryGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Customize",
                            fontSize = 13.sp,
                            color = AppColors.PrimaryGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (!qaConfig.isVisible || !qaConfig.hasAnyEnabled) {
                    // Collapsed / Hidden State with option to re-enable
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showConfigDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF9FAFB),
                        border = BorderStroke(1.dp, AppColors.BorderLight)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Tune,
                                        contentDescription = null,
                                        tint = AppColors.TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Quick Actions Hidden",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AppColors.TextPrimary
                                    )
                                    Text(
                                        text = "Tap Customize to enable desired features",
                                        fontSize = 12.sp,
                                        color = AppColors.TextMuted
                                    )
                                }
                            }
                            Text(
                                text = "Enable",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.PrimaryGreen
                            )
                        }
                    }
                } else {
                    // Active Configured Cards Grid (2 columns)
                    val enabledCards = mutableListOf<@Composable () -> Unit>()

                    if (qaConfig.showPayRent) {
                        enabledCards.add {
                            QuickActionCard(
                                icon = Icons.Outlined.AccountBalanceWallet,
                                title = "Pay Rent",
                                badgeText = if (isOverdue) "Overdue" else if (isDue) (pendingPayment?.amount ?: "Due") else "Paid",
                                badgeColor = if (isOverdue) Color(0xFFDC2626) else if (isDue) Color(0xFFD97706) else AppColors.PrimaryGreen,
                                description = if (isDue) "Pending rent due" else "Initiate rent payment",
                                onClick = { onNavigate("pay_rent") }
                            )
                        }
                    }

                    if (qaConfig.showReceipts) {
                        enabledCards.add {
                            val paidCount = payments.count { it.status.equals("Paid", ignoreCase = true) }
                            QuickActionCard(
                                icon = Icons.Outlined.Receipt,
                                title = "Receipts",
                                badgeText = if (paidCount > 0) "$paidCount Paid" else "History",
                                badgeColor = AppColors.PrimaryGreen,
                                description = "Payment history & PDF",
                                onClick = { onNavigate("receipt") }
                            )
                        }
                    }

                    if (qaConfig.showMaintenance) {
                        enabledCards.add {
                            QuickActionCard(
                                icon = Icons.Outlined.Build,
                                title = "Maintenance",
                                badgeText = activeRequest?.status ?: "New Issue",
                                badgeColor = if (activeRequest != null) Color(0xFF2563EB) else AppColors.PrimaryGreen,
                                description = "Submit & track repairs",
                                onClick = { onNavigate("new_maintenance") }
                            )
                        }
                    }

                    if (qaConfig.showChat) {
                        enabledCards.add {
                            QuickActionCard(
                                icon = Icons.Outlined.ChatBubbleOutline,
                                title = "Chat Box",
                                badgeText = user.landlordName.ifBlank { "Landlord" },
                                badgeColor = AppColors.PrimaryGreen,
                                description = "Tenant-landlord chat",
                                onClick = { onNavigate("chat") }
                            )
                        }
                    }

                    for (i in enabledCards.indices step 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                enabledCards[i]()
                            }
                            if (i + 1 < enabledCards.size) {
                                Box(modifier = Modifier.weight(1f)) {
                                    enabledCards[i + 1]()
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        if (i + 2 < enabledCards.size) {
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }

                if (showConfigDialog) {
                    QuickActionsConfigDialog(
                        currentConfig = qaConfig,
                        onDismiss = { showConfigDialog = false },
                        onSave = { updated ->
                            qaConfig = updated
                            TokenManager.saveQuickActionsConfig(updated)
                            showConfigDialog = false
                        }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // AI Rental Price Predictor Banner
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate("rental_prediction") },
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFEFFDF5),
                    border = BorderStroke(1.dp, Color(0xFFBBF7D0))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppColors.PrimaryGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI Rental Price Predictor",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary
                            )
                            Text(
                                text = "Estimate fair market rent using Random Forest ML",
                                fontSize = 12.sp,
                                color = AppColors.TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = AppColors.PrimaryGreen
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun GlanceCard(
    icon: ImageVector,
    label: String,
    mainVal: String,
    subText: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, AppColors.BorderLight)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFEFFDF5)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = AppColors.PrimaryGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = label,
                fontSize = 12.sp,
                color = AppColors.TextSecondary
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = mainVal,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subText,
                fontSize = 11.sp,
                color = AppColors.TextMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickActionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFEFFDF5)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = AppColors.PrimaryGreen,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = AppColors.TextPrimary
        )
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    title: String,
    badgeText: String,
    badgeColor: Color,
    description: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEFFDF5)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = AppColors.PrimaryGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = description,
                fontSize = 11.sp,
                color = AppColors.TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun QuickActionsConfigDialog(
    currentConfig: QuickActionsConfig,
    onDismiss: () -> Unit,
    onSave: (QuickActionsConfig) -> Unit
) {
    var isVisible by remember { mutableStateOf(currentConfig.isVisible) }
    var showPayRent by remember { mutableStateOf(currentConfig.showPayRent) }
    var showReceipts by remember { mutableStateOf(currentConfig.showReceipts) }
    var showMaintenance by remember { mutableStateOf(currentConfig.showMaintenance) }
    var showChat by remember { mutableStateOf(currentConfig.showChat) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFEFFDF5)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        tint = AppColors.PrimaryGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Customize Quick Actions",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                    Text(
                        text = "Tenant Dashboard Options",
                        fontSize = 12.sp,
                        color = AppColors.TextSecondary
                    )
                }
            }
        },
        text = {
            Column {
                Text(
                    text = "Configure which quick action cards appear on your dashboard. You can enable, disable or hide any action.",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Section visibility master toggle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF9FAFB),
                    border = BorderStroke(1.dp, AppColors.BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Show Quick Actions Section",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary
                            )
                            Text(
                                text = if (isVisible) "Visible on dashboard" else "Hidden from dashboard",
                                fontSize = 11.sp,
                                color = AppColors.TextMuted
                            )
                        }
                        Switch(
                            checked = isVisible,
                            onCheckedChange = { isVisible = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = AppColors.PrimaryGreen
                            )
                        )
                    }
                }

                if (isVisible) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Select Visible Action Cards",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    ConfigToggleItem(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        title = "1. Pay Rent",
                        subtitle = "Pending rent & payment gateway",
                        checked = showPayRent,
                        onCheckedChange = { showPayRent = it }
                    )

                    ConfigToggleItem(
                        icon = Icons.Outlined.Receipt,
                        title = "2. Receipts",
                        subtitle = "Payment history & PDF downloads",
                        checked = showReceipts,
                        onCheckedChange = { showReceipts = it }
                    )

                    ConfigToggleItem(
                        icon = Icons.Outlined.Build,
                        title = "3. Maintenance Request",
                        subtitle = "Complaints with photo capture",
                        checked = showMaintenance,
                        onCheckedChange = { showMaintenance = it }
                    )

                    ConfigToggleItem(
                        icon = Icons.Outlined.ChatBubbleOutline,
                        title = "4. Chat Box",
                        subtitle = "Tenant-landlord messaging",
                        checked = showChat,
                        onCheckedChange = { showChat = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        QuickActionsConfig(
                            isVisible = isVisible,
                            showPayRent = showPayRent,
                            showReceipts = showReceipts,
                            showMaintenance = showMaintenance,
                            showChat = showChat
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Preferences", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AppColors.TextSecondary)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
private fun ConfigToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (checked) Color(0xFFEFFDF5) else Color(0xFFF3F4F6)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) AppColors.PrimaryGreen else AppColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = AppColors.TextMuted
                )
            }
        }
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = AppColors.PrimaryGreen)
        )
    }
}
