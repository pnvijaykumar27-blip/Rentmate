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
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.smamove.rentmate.components.AiAssistantCard
import com.smamove.rentmate.components.AppBottomNavigation
import com.smamove.rentmate.components.AppButton
import com.smamove.rentmate.components.MintGradientBackground
import com.smamove.rentmate.components.RentMateCard
import com.smamove.rentmate.components.StatusBadge
import com.smamove.rentmate.data.local.TokenManager
import com.smamove.rentmate.data.remote.ApiClient
import com.smamove.rentmate.model.MaintenanceRequest
import com.smamove.rentmate.model.RentalPayment
import com.smamove.rentmate.model.User
import com.smamove.rentmate.model.UserRole
import com.smamove.rentmate.utils.AppColors
import com.smamove.rentmate.utils.LocationHelper

@Composable
fun TenantDashboardScreen(
    user: User,
    payments: List<RentalPayment> = emptyList(),
    requests: List<MaintenanceRequest> = emptyList(),
    onNavigate: (String) -> Unit
) {
    val pendingPayment = payments.firstOrNull { 
        it.status.equals("Pending", ignoreCase = true) || it.status.equals("Overdue", ignoreCase = true) 
    }
    val isDue = pendingPayment != null
    val isOverdue = pendingPayment?.status?.equals("Overdue", ignoreCase = true) == true
    val activeRequest = requests.firstOrNull { !it.status.equals("Completed", ignoreCase = true) }

    var showLocationDialog by remember { mutableStateOf(false) }
    var activeLocationName by remember { mutableStateOf<String?>(null) }

    val statusText = when {
        isOverdue -> "Rent Overdue"
        isDue -> "Payment Due"
        payments.isNotEmpty() -> "Rent Paid"
        else -> "Active Lease"
    }

    val dueDateText = when {
        pendingPayment != null -> pendingPayment.dateOrDue
        payments.isNotEmpty() -> "All caught up"
        else -> "Due 15th of the month"
    }

    val userLocationText = activeLocationName ?: when {
        user.city.isNotBlank() && user.area.isNotBlank() -> "${user.area}, ${user.city}"
        user.city.isNotBlank() -> user.city
        else -> "Poonamallee, Chennai"
    }

    val initials = user.name.split(" ")
        .filter { it.isNotBlank() }
        .map { it.first().uppercaseChar() }
        .firstOrNull()?.toString()
        ?.takeIf { it.isNotBlank() }
        ?: "V"

    Scaffold(
        containerColor = AppColors.BackgroundWhite,
        bottomBar = {
            AppBottomNavigation(
                currentRoute = "dashboard",
                userRole = UserRole.TENANT,
                onNavigate = onNavigate
            )
        }
    ) { paddingValues ->
        MintGradientBackground(
            modifier = Modifier.padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
            // ==================== TOP BAR ====================
            // [Profile Avatar (LEFT)] [Location Selector Pill (CENTER)] [Notification Button (RIGHT)]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Profile Button – LEFT (extreme left)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, AppColors.PrimaryGreen, CircleShape)
                        .clickable { onNavigate("profile") },
                    contentAlignment = Alignment.Center
                ) {
                    val fullUrl = user.getFullProfileImageUrl(ApiClient.getBaseUrl())
                    val photoModel: Any = if (fullUrl.startsWith("/")) java.io.File(fullUrl) else fullUrl
                    if (fullUrl.isNotBlank()) {
                        SubcomposeAsyncImage(
                            model = photoModel,
                            contentDescription = "Profile Photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            error = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(AppColors.SecondaryMint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AppColors.PrimaryGreen
                                    )
                                }
                            }
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(AppColors.SecondaryMint),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.PrimaryGreen
                            )
                        }
                    }
                }

                // 2. Location Button – CENTER (middle pill with location icon, address, and dropdown arrow)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.clickable { showLocationDialog = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = "Location",
                                tint = AppColors.PrimaryGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = userLocationText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = null,
                                tint = AppColors.TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // 3. Notification Button – RIGHT (extreme right)
                IconButton(
                    onClick = { onNavigate("messages") },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                .align(Alignment.TopEnd)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ==================== GREETING HEADER ====================
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Good Day,\n${user.name.ifBlank { "Aarav Shah" }}",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                    lineHeight = 34.sp,
                    letterSpacing = (-0.5).sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${user.propertyName.ifBlank { "Green Residency" }} · ${user.unitDetails.ifBlank { "Flat 204, Baner" }}",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // ==================== GREEN AI ASSISTANT CARD ====================
                AiAssistantCard(
                    onTryPredictionClick = { onNavigate("rental_prediction") }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // ==================== RENT DUE SOON SECTION ====================
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rent Due Soon",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                    StatusBadge(status = statusText)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Highlight Card for Rent (Pure White Rounded Card with Soft Shadow)
                RentMateCard(
                    cornerRadius = 20.dp,
                    elevation = 4.dp
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Monthly Rent",
                                    fontSize = 12.sp,
                                    color = AppColors.TextSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = pendingPayment?.amount ?: user.monthlyRent.ifBlank { "₹15,000" },
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.TextPrimary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AppColors.SecondaryMint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = AppColors.PrimaryGreen,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = if (isOverdue) AppColors.ErrorRed else AppColors.TextSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = dueDateText,
                                    fontSize = 12.sp,
                                    color = if (isOverdue) AppColors.ErrorRed else AppColors.TextSecondary,
                                    fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                                )
                            }

                            Text(
                                text = "View Receipts",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.PrimaryGreen,
                                modifier = Modifier.clickable { onNavigate("receipt") }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        AppButton(
                            text = if (isOverdue) "Pay Overdue Rent" else if (isDue) "Pay Rent" else "View Payment History",
                            icon = Icons.Outlined.Payment,
                            onClick = {
                                if (isDue) onNavigate("pay_rent") else onNavigate("payments")
                            },
                            backgroundColor = if (isOverdue) AppColors.ErrorRed else AppColors.PrimaryGreen,
                            height = 46.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // ==================== QUICK ACTIONS ====================
                Text(
                    text = "Quick Actions",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TenantQuickActionItem(
                        title = "Pay Rent",
                        icon = Icons.Outlined.AccountBalanceWallet,
                        onClick = { onNavigate("pay_rent") }
                    )
                    TenantQuickActionItem(
                        title = "Maintenance",
                        icon = Icons.Outlined.Build,
                        onClick = { onNavigate("new_maintenance") }
                    )
                    TenantQuickActionItem(
                        title = "Receipt",
                        icon = Icons.Outlined.ReceiptLong,
                        onClick = { onNavigate("receipt") }
                    )
                    TenantQuickActionItem(
                        title = "Chat",
                        icon = Icons.Outlined.ChatBubbleOutline,
                        onClick = { onNavigate("messages") }
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // ==================== OVERVIEW AT A GLANCE ====================
                Text(
                    text = "Rental Overview",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OverviewGlanceCard(
                        icon = Icons.Outlined.Home,
                        label = "Agreement",
                        title = if (user.leaseEnds.isNotBlank()) "Active Lease" else "Verified Lease",
                        subtitle = if (user.leaseEnds.isNotBlank()) "Ends ${user.leaseEnds}" else "Ends 30 Sep 2027",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("profile") }
                    )
                    OverviewGlanceCard(
                        icon = Icons.Outlined.Person,
                        label = "Landlord",
                        title = user.landlordName.ifBlank { "Rajesh Mehta" },
                        subtitle = "Direct Contact",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("messages") }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OverviewGlanceCard(
                        icon = Icons.Outlined.Build,
                        label = "Maintenance",
                        title = activeRequest?.status ?: if (requests.isNotEmpty()) "All Resolved" else "No Issues",
                        subtitle = activeRequest?.title ?: "${requests.size} total tickets",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("maintenance") }
                    )
                    OverviewGlanceCard(
                        icon = Icons.Outlined.AutoAwesome,
                        label = "AI Valuation",
                        title = "Rental Model",
                        subtitle = "85.02% Accuracy",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate("rental_prediction") }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
            }
        }
    }

    if (showLocationDialog) {
        var query by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showLocationDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Select Rental Location",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = AppColors.TextPrimary
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Search or select from Chennai rental hubs and other predefined cities.",
                        fontSize = 12.sp,
                        color = AppColors.TextSecondary
                    )

                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search location (e.g. Poonamallee, T. Nagar)...", fontSize = 12.sp, color = AppColors.TextMuted) },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = null, tint = AppColors.TextSecondary, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear", tint = AppColors.TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Text(
                        text = "Predefined Chennai Locations",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    LocationHelper.CHENNAI_PREDEFINED_LOCATIONS.filter {
                        query.isBlank() || it.locality.contains(query, ignoreCase = true) || it.displayName.contains(query, ignoreCase = true)
                    }.forEach { loc ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeLocationName = "${loc.locality}, ${loc.city}"
                                    showLocationDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = loc.locality,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${loc.city}, ${loc.state} ${loc.postalCode}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Other Metros & Locations",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextSecondary
                    )

                    LocationHelper.OTHER_PREDEFINED_LOCATIONS.filter {
                        query.isBlank() || it.locality.contains(query, ignoreCase = true) || it.city.contains(query, ignoreCase = true)
                    }.forEach { loc ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    activeLocationName = "${loc.locality}, ${loc.city}"
                                    showLocationDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = loc.locality,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${loc.city}, ${loc.state}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLocationDialog = false
                        onNavigate("properties")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Browse Properties")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocationDialog = false }) {
                    Text("Close", color = AppColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun TenantQuickActionItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp, horizontal = 2.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.size(56.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = AppColors.PrimaryGreen,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextPrimary
        )
    }
}

@Composable
private fun OverviewGlanceCard(
    icon: ImageVector,
    label: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = AppColors.PrimaryGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = AppColors.TextMuted,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = AppColors.TextSecondary,
                maxLines = 1
            )
        }
    }
}
