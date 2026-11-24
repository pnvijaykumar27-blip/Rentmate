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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smamove.rentmate.components.AppButton
import com.smamove.rentmate.components.AppTopHeader
import com.smamove.rentmate.model.User
import com.smamove.rentmate.utils.AppColors

@Composable
fun PayRentScreen(
    user: User = User(),
    amountDue: String = "",
    dueDate: String = "",
    onPaySuccess: (String, (Boolean, String?) -> Unit) -> Unit,
    onBackClick: () -> Unit
) {
    var selectedMethod by remember { mutableStateOf("UPI (Google Pay)") }
    var isProcessing by remember { mutableStateOf(false) }
    var paymentStatus by remember { mutableStateOf("Pending") } // Pending, Processing, Successful, Failed
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val displayAmount = when {
        amountDue.isNotBlank() -> amountDue
        user.monthlyRent.isNotBlank() -> user.monthlyRent
        else -> "₹15,000"
    }

    val displayDueDate = when {
        dueDate.isNotBlank() -> dueDate
        else -> "Due 15th of the Month"
    }

    Scaffold(
        containerColor = AppColors.Background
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Pay Rent",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Secure payment processed by backend",
                            fontSize = 14.sp,
                            color = AppColors.TextSecondary
                        )
                    }

                    // Live Payment Status Chip
                    val (statusBg, statusTextCol) = when (paymentStatus) {
                        "Successful" -> Pair(AppColors.Secondary, AppColors.PrimaryDark)
                        "Failed" -> Pair(AppColors.ErrorBg, AppColors.Error)
                        "Processing" -> Pair(Color(0xFFEFF6FF), Color(0xFF2563EB))
                        else -> Pair(Color(0xFFFFFBEB), Color(0xFFD97706))
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = statusBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(statusTextCol)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = paymentStatus,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = statusTextCol
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Rent Due Summary Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shadowElevation = 0.5.dp
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AppColors.Secondary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Home,
                                    contentDescription = null,
                                    tint = AppColors.Primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = user.propertyName.ifBlank { "Rental Residence" },
                                    fontSize = 16.sp,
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

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = AppColors.CardBorder)
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Monthly Rent Due",
                                    fontSize = 13.sp,
                                    color = AppColors.TextSecondary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = displayAmount,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.PrimaryDark
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Due Date",
                                    fontSize = 13.sp,
                                    color = AppColors.TextSecondary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = displayDueDate,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD97706)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Paid To Landlord",
                                fontSize = 13.sp,
                                color = AppColors.TextSecondary
                            )
                            Text(
                                text = user.landlordName.ifBlank { "Property Landlord" },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppColors.TextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Select Payment Method",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Payment Options
                PaymentMethodOption(
                    title = "UPI (Google Pay, PhonePe, Paytm)",
                    sub = "Instant gateway verification & digital receipt",
                    icon = Icons.Outlined.QrCode,
                    isSelected = selectedMethod.startsWith("UPI"),
                    onSelect = { selectedMethod = "UPI (Google Pay)" }
                )

                Spacer(modifier = Modifier.height(10.dp))

                PaymentMethodOption(
                    title = "Debit / Credit Card (Tokenized)",
                    sub = "Visa, Mastercard, RuPay · Verified secure channel",
                    icon = Icons.Outlined.CreditCard,
                    isSelected = selectedMethod.startsWith("Card"),
                    onSelect = { selectedMethod = "Card (Tokenized)" }
                )

                Spacer(modifier = Modifier.height(10.dp))

                PaymentMethodOption(
                    title = "Net Banking",
                    sub = "All major Indian scheduled banks supported",
                    icon = Icons.Outlined.AccountBalance,
                    isSelected = selectedMethod.startsWith("Net Banking"),
                    onSelect = { selectedMethod = "Net Banking" }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Security Note
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AppColors.SurfaceLight,
                    border = BorderStroke(1.dp, AppColors.CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = AppColors.Primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Security guarantee: RentMate does not store banking credentials, PINs, or card CVVs. Payments are processed securely via verified tokens.",
                            fontSize = 11.sp,
                            color = AppColors.TextMuted,
                            lineHeight = 15.sp
                        )
                    }
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AppColors.ErrorBg,
                        border = BorderStroke(1.dp, AppColors.ErrorBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = AppColors.Error,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = errorMessage ?: "Payment initiation failed",
                                fontSize = 12.sp,
                                color = AppColors.Error
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (isProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = AppColors.Primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                } else {
                    AppButton(
                        text = if (paymentStatus == "Failed") "Retry Payment ($displayAmount)" else "Pay $displayAmount",
                        onClick = {
                            isProcessing = true
                            paymentStatus = "Processing"
                            errorMessage = null
                            onPaySuccess(selectedMethod) { success, err ->
                                isProcessing = false
                                if (success) {
                                    paymentStatus = "Successful"
                                } else {
                                    paymentStatus = "Failed"
                                    errorMessage = err ?: "Payment processing failed. Please try again."
                                }
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun PaymentMethodOption(
    title: String,
    sub: String,
    icon: ImageVector,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) AppColors.Primary else AppColors.TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = sub,
                    fontSize = 12.sp,
                    color = AppColors.TextSecondary
                )
            }

            RadioButton(
                selected = isSelected,
                onClick = onSelect,
                colors = RadioButtonDefaults.colors(
                    selectedColor = AppColors.Primary
                )
            )
        }
    }
}
