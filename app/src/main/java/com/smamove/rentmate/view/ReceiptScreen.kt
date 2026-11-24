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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smamove.rentmate.components.AppBottomNavigation
import com.smamove.rentmate.components.AppButton
import com.smamove.rentmate.components.AppTopHeader
import com.smamove.rentmate.components.StatusBadge
import com.smamove.rentmate.model.RentReceipt
import com.smamove.rentmate.model.RentalPayment
import com.smamove.rentmate.model.UserRole
import com.smamove.rentmate.utils.AppColors
import com.smamove.rentmate.utils.PdfReceiptGenerator

@Composable
fun ReceiptScreen(
    receipt: RentReceipt? = null,
    payments: List<RentalPayment> = emptyList(),
    userRole: UserRole,
    onSelectPayment: (String) -> Unit = {},
    onBackClick: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf("Receipt") }

    val paidPayments = payments.filter { it.status.equals("Paid", ignoreCase = true) }

    Scaffold(
        containerColor = AppColors.Background,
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
                    text = "Rent Receipts",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Verified digital receipts and payment ledger from MySQL",
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Tab Selector
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AppColors.SurfaceLight,
                    border = BorderStroke(1.dp, AppColors.CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selectedTab == "Receipt") AppColors.Primary else Color.Transparent)
                                .clickable { selectedTab = "Receipt" }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Current Receipt",
                                fontSize = 13.sp,
                                fontWeight = if (selectedTab == "Receipt") FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == "Receipt") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selectedTab == "History") AppColors.Primary else Color.Transparent)
                                .clickable { selectedTab = "History" }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Payment History (${paidPayments.size})",
                                fontSize = 13.sp,
                                fontWeight = if (selectedTab == "History") FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == "History") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (selectedTab == "History") {
                    // Payment History List
                    if (paidPayments.isEmpty()) {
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
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = null,
                                    tint = AppColors.TextMuted,
                                    modifier = Modifier.size(38.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No Payment History Yet",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.TextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Payments made through the app will show their transaction history here.",
                                    fontSize = 13.sp,
                                    color = AppColors.TextSecondary
                                )
                            }
                        }
                    } else {
                        paidPayments.forEach { p ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .clickable {
                                        onSelectPayment(p.id)
                                        selectedTab = "Receipt"
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                shadowElevation = 0.5.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = p.tenantName.ifBlank { "Rent Payment" },
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.TextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${p.propertyDetails} · ${p.dateOrDue}",
                                            fontSize = 12.sp,
                                            color = AppColors.TextSecondary
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = p.amount,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.PrimaryDark
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        StatusBadge(status = p.status)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Current Digital Receipt View
                    if (receipt == null) {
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
                                CircularProgressIndicator(
                                    color = AppColors.Primary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Loading receipt...",
                                    fontSize = 14.sp,
                                    color = AppColors.TextSecondary
                                )
                            }
                        }
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shadowElevation = 1.dp
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                // Header: RentMate AI Verified Receipt
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(AppColors.Secondary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ReceiptLong,
                                                contentDescription = null,
                                                tint = AppColors.Primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "RentMate AI",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AppColors.TextPrimary
                                            )
                                            Text(
                                                text = "Official e-Receipt",
                                                fontSize = 11.sp,
                                                color = AppColors.TextSecondary
                                            )
                                        }
                                    }

                                    StatusBadge(status = "Paid")
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = AppColors.CardBorder)
                                Spacer(modifier = Modifier.height(16.dp))

                                // Main Amount Paid
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Amount Paid",
                                        fontSize = 12.sp,
                                        color = AppColors.TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = receipt.amount,
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = AppColors.PrimaryDark
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Receipt #${receipt.receiptNumber}",
                                        fontSize = 12.sp,
                                        color = AppColors.TextMuted,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Spacer(modifier = Modifier.height(18.dp))
                                HorizontalDivider(color = AppColors.CardBorder)
                                Spacer(modifier = Modifier.height(18.dp))

                                DetailRow(label = "Tenant Name", value = receipt.tenantName)
                                Spacer(modifier = Modifier.height(10.dp))
                                DetailRow(label = "Property Details", value = receipt.propertyDetails)
                                Spacer(modifier = Modifier.height(10.dp))
                                DetailRow(label = "Transaction ID", value = receipt.transactionId)
                                Spacer(modifier = Modifier.height(10.dp))
                                DetailRow(label = "Payment Period / Notes", value = receipt.notes.ifBlank { "Monthly Rent" })
                                Spacer(modifier = Modifier.height(10.dp))
                                DetailRow(label = "Payment Date", value = receipt.issueDate)
                                Spacer(modifier = Modifier.height(10.dp))
                                DetailRow(label = "Payment Method", value = receipt.paymentMethod)
                                Spacer(modifier = Modifier.height(10.dp))
                                DetailRow(label = "Landlord", value = receipt.landlordName)

                                Spacer(modifier = Modifier.height(20.dp))

                                AppButton(
                                    text = "Download PDF Receipt",
                                    icon = Icons.Outlined.FileDownload,
                                    onClick = {
                                        PdfReceiptGenerator.generateAndOpenReceiptPdf(context, receipt)
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = AppColors.TextSecondary
        )
        Text(
            text = value.ifBlank { "—" },
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextPrimary
        )
    }
}
