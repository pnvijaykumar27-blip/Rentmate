package com.smamove.rentmate.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
    var selectedTab by remember { mutableStateOf("Receipt") } // "Receipt" or "History"

    val paidPayments = payments.filter { it.status.equals("Paid", ignoreCase = true) }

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
                    color = Color(0xFFF3F4F6),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TabButton(
                            text = "Current Receipt",
                            isSelected = selectedTab == "Receipt",
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTab = "Receipt" }
                        )
                        TabButton(
                            text = "Payment History (${paidPayments.size})",
                            isSelected = selectedTab == "History",
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTab = "History" }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (selectedTab == "History") {
                    // Payment History List
                    if (paidPayments.isEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF9FAFB),
                            border = BorderStroke(1.dp, AppColors.BorderLight)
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
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.TextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Payments made through the app will show their transaction history and downloadable PDF receipts here.",
                                    fontSize = 13.sp,
                                    color = AppColors.TextSecondary,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Previous Verified Payments",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        paidPayments.forEach { pmt ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp)
                                    .clickable {
                                        onSelectPayment(pmt.id)
                                        selectedTab = "Receipt"
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, AppColors.BorderLight)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0xFFEFFDF5)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Receipt,
                                                contentDescription = null,
                                                tint = AppColors.PrimaryGreen,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = pmt.propertyDetails.ifBlank { "Rental Rent" },
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AppColors.TextPrimary
                                            )
                                            Text(
                                                text = pmt.dateOrDue,
                                                fontSize = 12.sp,
                                                color = AppColors.TextSecondary
                                            )
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = pmt.amount,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.TextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        StatusBadge(status = pmt.status)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Active Receipt Details View
                    if (receipt == null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF9FAFB),
                            border = BorderStroke(1.dp, AppColors.BorderLight)
                        ) {
                            Column(
                                modifier = Modifier.padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Receipt,
                                    contentDescription = null,
                                    tint = AppColors.TextMuted,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No Active Receipt",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.TextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Select a completed payment from history or pay rent to generate a digital PDF receipt.",
                                    fontSize = 13.sp,
                                    color = AppColors.TextSecondary,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    } else {
                        // Official Receipt Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, AppColors.BorderLight)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFFEFFDF5)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        tint = AppColors.PrimaryGreen,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Total Amount Paid",
                                    fontSize = 13.sp,
                                    color = AppColors.TextSecondary
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = receipt.amount.ifBlank { "₹0" },
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.TextPrimary
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                StatusBadge(status = "Paid")

                                Spacer(modifier = Modifier.height(18.dp))
                                HorizontalDivider(color = AppColors.BorderLight)
                                Spacer(modifier = Modifier.height(18.dp))

                                ReceiptItemRow(label = "Receipt Number", value = receipt.receiptNumber)
                                Spacer(modifier = Modifier.height(12.dp))
                                ReceiptItemRow(label = "Rental Property", value = receipt.propertyDetails.ifBlank { "Rental Residence" })
                                Spacer(modifier = Modifier.height(12.dp))
                                ReceiptItemRow(label = "Tenant Name", value = receipt.tenantName)
                                Spacer(modifier = Modifier.height(12.dp))
                                ReceiptItemRow(label = "Landlord Name", value = receipt.landlordName.ifBlank { "Landlord" })
                                Spacer(modifier = Modifier.height(12.dp))
                                ReceiptItemRow(label = "Payment Gateway", value = receipt.paymentMethod.ifBlank { "UPI" })
                                Spacer(modifier = Modifier.height(12.dp))
                                ReceiptItemRow(label = "Transaction ID", value = receipt.transactionId.ifBlank { "TXN-VERIFIED" })
                                Spacer(modifier = Modifier.height(12.dp))
                                ReceiptItemRow(label = "Payment Date", value = receipt.issueDate)

                                Spacer(modifier = Modifier.height(18.dp))
                                HorizontalDivider(color = AppColors.BorderLight)
                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = if (receipt.notes.isNotBlank()) receipt.notes else "Digitally verified and recorded in MySQL database.",
                                    fontSize = 12.sp,
                                    color = AppColors.TextSecondary,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Real PDF Download Button
                        AppButton(
                            text = "Download Receipt (PDF)",
                            icon = Icons.Outlined.FileDownload,
                            onClick = {
                                PdfReceiptGenerator.generateAndOpenReceiptPdf(context, receipt)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Official digital rent receipt. Stored securely in database.",
                    fontSize = 12.sp,
                    color = AppColors.TextMuted,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun TabButton(
    text: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) Color.White else Color.Transparent,
        shadowElevation = if (isSelected) 1.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) AppColors.PrimaryGreen else AppColors.TextSecondary
            )
        }
    }
}

@Composable
private fun ReceiptItemRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = AppColors.TextSecondary
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextPrimary
        )
    }
}
