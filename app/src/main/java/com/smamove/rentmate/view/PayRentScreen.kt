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
    onPaySuccess: (String) -> Unit,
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
        containerColor = Color.White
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
                            text = "Secure payment verified by backend",
                            fontSize = 14.sp,
                            color = AppColors.TextSecondary
                        )
                    }

                    // Live Payment Status Chip
                    val statusBg = when (paymentStatus) {
                        "Successful" -> Color(0xFFEFFDF5)
                        "Failed" -> Color(0xFFFEF2F2)
                        "Processing" -> Color(0xFFEFF6FF)
                        else -> Color(0xFFFFFBEB)
                    }
                    val statusTextCol = when (paymentStatus) {
                        "Successful" -> AppColors.PrimaryGreen
                        "Failed" -> Color(0xFFDC2626)
                        "Processing" -> Color(0xFF2563EB)
                        else -> Color(0xFFD97706)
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
                                    .clip(RoundedCornerShape(4.dp))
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, AppColors.BorderLight)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFEFFDF5)),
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
                                    fontSize = 17.sp,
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
                        HorizontalDivider(color = AppColors.BorderLight)
                        Spacer(modifier = Modifier.height(16.dp))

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
                                    color = AppColors.TextPrimary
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
                                    fontSize = 14.sp,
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
                    text = "Select Payment Gateway / Method",
                    fontSize = 18.sp,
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

                Spacer(modifier = Modifier.height(12.dp))

                PaymentMethodOption(
                    title = "Debit / Credit Card (Tokenized)",
                    sub = "Visa, Mastercard, RuPay · Zero sensitive card data stored",
                    icon = Icons.Outlined.CreditCard,
                    isSelected = selectedMethod.startsWith("Card"),
                    onSelect = { selectedMethod = "Card (Tokenized)" }
                )

                Spacer(modifier = Modifier.height(12.dp))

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
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF9FAFB),
                    border = BorderStroke(1.dp, AppColors.BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = AppColors.PrimaryGreen,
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
                        color = Color(0xFFFEF2F2),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = errorMessage ?: "Payment initiation failed",
                                fontSize = 12.sp,
                                color = Color(0xFFDC2626)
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
                            color = AppColors.PrimaryGreen,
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
                            onPaySuccess(selectedMethod)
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
        color = if (isSelected) Color(0xFFEFFDF5) else Color.White,
        border = BorderStroke(
            1.dp,
            if (isSelected) AppColors.PrimaryGreen else AppColors.BorderLight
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
                    .background(if (isSelected) Color.White else Color(0xFFF9FAFB)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) AppColors.PrimaryGreen else AppColors.TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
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
                    selectedColor = AppColors.PrimaryGreen
                )
            )
        }
    }
}
