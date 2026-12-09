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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smamove.rentmate.components.AppBottomNavigation
import com.smamove.rentmate.components.AppTopHeader
import com.smamove.rentmate.components.MintGradientBackground
import com.smamove.rentmate.components.StatusBadge
import com.smamove.rentmate.data.remote.dto.LandlordStatsDto
import com.smamove.rentmate.model.MaintenanceRequest
import com.smamove.rentmate.model.Property
import com.smamove.rentmate.model.RentalPayment
import com.smamove.rentmate.model.User
import com.smamove.rentmate.model.UserRole
import com.smamove.rentmate.utils.AppColors

@Composable
fun LandlordDashboardScreen(
    user: User,
    properties: List<Property> = emptyList(),
    stats: LandlordStatsDto = LandlordStatsDto(),
    payments: List<RentalPayment> = emptyList(),
    requests: List<MaintenanceRequest> = emptyList(),
    onNavigate: (String) -> Unit
) {
    // Dynamic Stats calculation
    val totalProps = if (stats.totalProperties > 0) stats.totalProperties else properties.size
    val occupiedProps = if (stats.totalProperties > 0) stats.occupiedProperties else properties.count { it.status == "Occupied" }
    val vacantProps = if (stats.totalProperties > 0) stats.vacantProperties else properties.count { it.status == "Vacant" }

    // Live Payment Analytics
    val paidPayments = payments.filter { it.status.equals("Paid", ignoreCase = true) }
    val pendingPayments = payments.filter { it.status.equals("Pending", ignoreCase = true) }
    val overduePayments = payments.filter { it.status.equals("Overdue", ignoreCase = true) }

    val totalCollectedText = stats.collectedRent.ifBlank { "₹0" }
    val pendingRentText = stats.pendingRent.ifBlank { "₹0" }

    val totalMaintNew = requests.count { it.status.equals("Submitted", ignoreCase = true) }
    val totalMaintInProgress = requests.count {
        it.status.equals("In Progress", ignoreCase = true) ||
        it.status.equals("Acknowledged", ignoreCase = true) ||
        it.status.equals("Repair Scheduled", ignoreCase = true)
    }
    val totalMaintCompleted = requests.count {
        it.status.equals("Completed", ignoreCase = true) ||
        it.status.equals("Visit & Resolution", ignoreCase = true)
    }

    Scaffold(
        containerColor = AppColors.Background,
        bottomBar = {
            AppBottomNavigation(
                currentRoute = "dashboard",
                userRole = UserRole.LANDLORD,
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
            AppTopHeader()

            Spacer(modifier = Modifier.height(8.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Welcome back,\n${user.name.ifBlank { "Landlord" }}",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary,
                    lineHeight = 34.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Your portfolio at a glance · Live Database Records",
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Stats Grid (2x2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatBox(
                            icon = Icons.Outlined.Apartment,
                            label = "Total Properties:",
                            valText = totalProps.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        StatBox(
                            icon = Icons.Outlined.CheckCircle,
                            label = "Occupied:",
                            valText = occupiedProps.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatBox(
                            icon = Icons.Outlined.Home,
                            label = "Vacant:",
                            valText = vacantProps.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        StatBox(
                            icon = Icons.Outlined.AccountBalanceWallet,
                            label = "Pending Rent:",
                            valText = pendingRentText,
                            modifier = Modifier.weight(1.1f),
                            isHighlight = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Quick Actions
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
                    LandlordQuickAction(
                        icon = Icons.Outlined.AddHome,
                        label = "Add Property",
                        onClick = { onNavigate("properties") }
                    )
                    LandlordQuickAction(
                        icon = Icons.Outlined.PersonAdd,
                        label = "Add Tenant",
                        onClick = { onNavigate("tenants") }
                    )
                    LandlordQuickAction(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        label = "Collect Rent",
                        onClick = { onNavigate("payments") }
                    )
                    LandlordQuickAction(
                        icon = Icons.Outlined.Build,
                        label = "Maintenance",
                        onClick = { onNavigate("maintenance") }
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Properties Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Properties",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                    Text(
                        text = "View all $totalProps",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.PrimaryDark,
                        modifier = Modifier.clickable { onNavigate("properties") }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (properties.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = AppColors.SurfaceLight,
                        border = BorderStroke(1.dp, AppColors.CardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No properties found in database.", color = AppColors.TextSecondary, fontSize = 14.sp)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        properties.take(2).forEach { prop ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onNavigate("properties") },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                shadowElevation = 0.5.dp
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
                                                .background(AppColors.Secondary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Home,
                                                contentDescription = null,
                                                tint = AppColors.Primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = AppColors.TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = prop.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AppColors.TextPrimary
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.LocationOn,
                                            contentDescription = null,
                                            tint = AppColors.Primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (prop.city.isNotBlank() && !prop.address.contains(prop.city, ignoreCase = true)) {
                                                "${prop.address}, ${prop.city}"
                                            } else {
                                                prop.address
                                            },
                                            fontSize = 12.sp,
                                            color = AppColors.TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusBadge(status = prop.status)
                                        Text(
                                            text = prop.rentAmount,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.PrimaryDark
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Showing ${properties.take(2).size} of $totalProps properties",
                    fontSize = 12.sp,
                    color = AppColors.TextMuted
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Rent Collection Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rent Collection",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                    Text(
                        text = "Live Summary",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.PrimaryDark,
                        modifier = Modifier.clickable { onNavigate("payments") }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shadowElevation = 0.5.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Collected", fontSize = 12.sp, color = AppColors.TextSecondary)
                                Text(totalCollectedText, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppColors.PrimaryDark)
                                Text("${paidPayments.size} tenants", fontSize = 11.sp, color = AppColors.TextMuted)
                            }

                            Column {
                                Text("Pending", fontSize = 12.sp, color = AppColors.TextSecondary)
                                Text(pendingRentText, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                                Text("${pendingPayments.size} tenants", fontSize = 11.sp, color = AppColors.TextMuted)
                            }

                            Column {
                                Text("Overdue", fontSize = 12.sp, color = AppColors.TextSecondary)
                                Text(
                                    text = if (overduePayments.isNotEmpty()) "₹${overduePayments.size * 15000}" else "₹0",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309)
                                )
                                Text("${overduePayments.size} overdue", fontSize = 11.sp, color = AppColors.TextMuted)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Green progress bar
                        val progressFraction = if (payments.isNotEmpty()) {
                            paidPayments.size.toFloat() / payments.size.toFloat()
                        } else 0.5f

                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = AppColors.Primary,
                            trackColor = AppColors.SurfaceLight
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Overdue is included in Pending Rent, not additional.",
                            fontSize = 11.sp,
                            color = AppColors.TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Maintenance Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Maintenance",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                    Text(
                        text = "View requests (${requests.size})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.PrimaryDark,
                        modifier = Modifier.clickable { onNavigate("maintenance") }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MaintStatCard(icon = Icons.AutoMirrored.Outlined.Assignment, count = totalMaintNew.toString(), label = "New Requests", modifier = Modifier.weight(1f))
                    MaintStatCard(icon = Icons.Outlined.Build, count = totalMaintInProgress.toString(), label = "In Progress", modifier = Modifier.weight(1f))
                    MaintStatCard(icon = Icons.Outlined.CheckCircle, count = totalMaintCompleted.toString(), label = "Completed", modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(20.dp))

                // AI Rental Price Predictor Card for Landlords
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate("rental_prediction") },
                    shape = RoundedCornerShape(16.dp),
                    color = AppColors.Secondary,
                    border = BorderStroke(1.dp, AppColors.MintBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppColors.Primary),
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
                                text = "AI Rental Price Valuation",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary
                            )
                            Text(
                                text = "Benchmark & optimize property rates with ML",
                                fontSize = 12.sp,
                                color = AppColors.TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = AppColors.PrimaryDark
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
            }
        }
    }
}

@Composable
private fun StatBox(
    icon: ImageVector,
    label: String,
    valText: String,
    modifier: Modifier = Modifier,
    isHighlight: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (isHighlight) 3.dp else 2.dp,
        border = BorderStroke(1.dp, if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    color = AppColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = valText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isHighlight) AppColors.Primary else AppColors.TextMuted,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun LandlordQuickAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.size(54.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = AppColors.Primary,
                    modifier = Modifier.size(24.dp)
                )
            }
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
private fun MaintStatCard(
    icon: ImageVector,
    count: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AppColors.Primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = count,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = AppColors.TextSecondary
            )
        }
    }
}
