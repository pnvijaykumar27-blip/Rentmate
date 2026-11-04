package com.smamove.rentmate.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.smamove.rentmate.model.RentalPayment
import com.smamove.rentmate.model.UserRole
import com.smamove.rentmate.utils.AppColors

@Composable
fun PaymentScreen(
    payments: List<RentalPayment>,
    userRole: UserRole,
    onBackClick: () -> Unit,
    onNavigate: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf("Paid") }

    // Calculate real live metrics from payments
    val paidList = payments.filter { it.status.equals("Paid", ignoreCase = true) }
    val pendingList = payments.filter { it.status.equals("Pending", ignoreCase = true) }
    val overdueList = payments.filter { it.status.equals("Overdue", ignoreCase = true) }

    fun parseAmount(amtStr: String): Double {
        val clean = amtStr.replace("₹", "").replace(",", "").trim()
        return clean.toDoubleOrNull() ?: 0.0
    }

    val totalPaid = paidList.sumOf { parseAmount(it.amount) }
    val totalPending = pendingList.sumOf { parseAmount(it.amount) } + overdueList.sumOf { parseAmount(it.amount) }
    val totalOverdue = overdueList.sumOf { parseAmount(it.amount) }

    val progressFraction = if (totalPaid + totalPending > 0) {
        (totalPaid / (totalPaid + totalPending)).toFloat()
    } else 1.0f

    val displayedPayments = when (selectedTab) {
        "Paid" -> paidList
        "Pending" -> pendingList
        "Overdue" -> overdueList
        else -> payments
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            AppBottomNavigation(
                currentRoute = "payments",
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
                    text = "Rent Collection",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Live payment records from database",
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFFDF5))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Pending Rent · ${pendingList.size + overdueList.size} tenant(s)",
                                    fontSize = 12.sp,
                                    color = AppColors.TextSecondary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "₹${String.format("%,.0f", totalPending)}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.TextPrimary
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Paid · ${paidList.size} tenant(s)",
                                    fontSize = 12.sp,
                                    color = AppColors.TextSecondary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "₹${String.format("%,.0f", totalPaid)}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.PrimaryGreen
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = AppColors.PrimaryGreen,
                            trackColor = Color(0xFFE5E7EB)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Overdue: ₹${String.format("%,.0f", totalOverdue)} · ${overdueList.size} overdue record(s)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (overdueList.isNotEmpty()) Color(0xFFB45309) else AppColors.PrimaryGreen
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "Overdue is included in Pending Rent, not additional.",
                            fontSize = 12.sp,
                            color = AppColors.TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Filter pills with dynamic counts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterPill(
                        label = "Paid (${paidList.size})",
                        isSelected = selectedTab == "Paid",
                        onClick = { selectedTab = "Paid" },
                        modifier = Modifier.weight(1f)
                    )
                    FilterPill(
                        label = "Pending (${pendingList.size})",
                        isSelected = selectedTab == "Pending",
                        onClick = { selectedTab = "Pending" },
                        modifier = Modifier.weight(1f)
                    )
                    FilterPill(
                        label = "Overdue (${overdueList.size})",
                        isSelected = selectedTab == "Overdue",
                        onClick = { selectedTab = "Overdue" },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Payments list
                if (displayedPayments.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF9FAFB),
                        border = BorderStroke(1.dp, AppColors.BorderLight)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No $selectedTab payment records found.",
                                fontSize = 14.sp,
                                color = AppColors.TextSecondary
                            )
                        }
                    }
                } else {
                    displayedPayments.forEach { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .clickable {
                                    if (item.status.equals("Paid", true)) {
                                        onNavigate("receipt")
                                    } else {
                                        onNavigate("pay_rent")
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, AppColors.BorderLight)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column {
                                        Text(
                                            text = item.tenantName,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.TextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = item.propertyDetails,
                                            fontSize = 12.sp,
                                            color = AppColors.TextSecondary
                                        )
                                    }

                                    Text(
                                        text = item.amount,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AppColors.TextPrimary
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.dateOrDue,
                                        fontSize = 12.sp,
                                        color = AppColors.TextMuted
                                    )
                                    StatusBadge(status = item.status)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                AppButton(
                    text = if (userRole == UserRole.TENANT) "Pay Rent" else "Collect Rent",
                    icon = Icons.Outlined.AccountBalanceWallet,
                    onClick = { onNavigate("pay_rent") }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) AppColors.PrimaryGreen else Color.White)
            .border(
                1.dp,
                if (isSelected) AppColors.PrimaryGreen else AppColors.BorderLight,
                RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else AppColors.TextSecondary
        )
    }
}
