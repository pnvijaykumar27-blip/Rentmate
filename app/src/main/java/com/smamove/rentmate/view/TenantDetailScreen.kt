package com.smamove.rentmate.view

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.smamove.rentmate.components.AppTopHeader
import com.smamove.rentmate.data.remote.ApiClient
import com.smamove.rentmate.model.TenantDetail
import com.smamove.rentmate.utils.AppColors

@Composable
fun TenantDetailScreen(
    detail: TenantDetail?,
    isLoading: Boolean,
    isSubmitting: Boolean,
    onBackClick: () -> Unit,
    onUpdateTenant: (
        leaseId: Int,
        tenantId: Int,
        name: String,
        phone: String,
        email: String,
        monthlyRent: Double,
        securityDeposit: Double,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onDeleteTenant: (
        leaseId: Int,
        tenantId: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(containerColor = AppColors.Background) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            AppTopHeader(onBackClick = onBackClick)

            if (isLoading && detail == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AppColors.PrimaryGreen)
                }
            } else if (detail == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Unable to load tenant details.", color = AppColors.TextSecondary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header Card
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = AppColors.Surface,
                            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (detail.profileImage.isNotBlank()) {
                                    val fullUrl = if (detail.profileImage.startsWith("http")) detail.profileImage
                                    else ApiClient.getBaseUrl().trimEnd('/') + "/" + detail.profileImage.trimStart('/')
                                    AsyncImage(
                                        model = fullUrl,
                                        contentDescription = detail.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(CircleShape)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(CircleShape)
                                            .background(AppColors.Secondary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = detail.name.take(2).uppercase(),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.PrimaryGreen
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = detail.name,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AppColors.TextPrimary
                                    )
                                    Text(text = detail.phone, fontSize = 13.sp, color = AppColors.TextSecondary)
                                    Text(text = detail.email, fontSize = 13.sp, color = AppColors.TextSecondary)
                                }
                            }
                        }
                    }

                    // Quick Actions: Call, Edit, Remove
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${detail.phone}"))
                                    context.startActivity(dialIntent)
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Call", fontSize = 13.sp)
                            }
                            Button(
                                onClick = { showEditDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryGreen)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit", fontSize = 13.sp)
                            }
                            OutlinedButton(
                                onClick = { showDeleteConfirm = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFD32F2F))
                            ) {
                                Icon(Icons.Outlined.PersonRemove, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Remove", color = Color(0xFFD32F2F), fontSize = 13.sp)
                            }
                        }
                    }

                    // Property & Lease Info
                    item {
                        DetailSectionCard(title = "Property & Rent Details") {
                            DetailRow("Property", detail.propertyName)
                            DetailRow("Address", "${detail.propertyAddress}, ${detail.propertyCity}")
                            if (detail.unitNumber.isNotBlank()) DetailRow("Unit", detail.unitNumber)
                            DetailRow("Monthly Rent", "₹${detail.monthlyRent.toInt()}")
                            DetailRow("Security Deposit", "₹${detail.depositAmount.toInt()}")
                            DetailRow("Move-in Date", detail.joiningDate)
                            DetailRow("Lease Ends", detail.leaseEnds)
                            DetailRow("Lease Status", detail.agreementStatus)
                            if (detail.landlordName.isNotBlank()) {
                                DetailRow("Landlord / Manager", "${detail.landlordName} (${detail.landlordPhone})")
                            }
                        }
                    }

                    // Payment History
                    item {
                        Text(
                            text = "Payment History (${detail.payments.size})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                    }

                    if (detail.payments.isEmpty()) {
                        item {
                            Text("No payment records yet.", fontSize = 13.sp, color = AppColors.TextSecondary)
                        }
                    } else {
                        items(detail.payments) { pmt ->
                            val statusColor = when {
                                pmt.status.equals("Paid", true) -> Color(0xFF079B68)
                                pmt.status.equals("Overdue", true) -> Color(0xFFD32F2F)
                                else -> Color(0xFFE67E22)
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = AppColors.Surface,
                                border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("₹${pmt.amount.toInt()}", fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                                        Text("Due: ${pmt.dueDate}", fontSize = 12.sp, color = AppColors.TextSecondary)
                                    }
                                    Text(pmt.status, color = statusColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    // Maintenance Requests
                    item {
                        Text(
                            text = "Maintenance Requests (${detail.maintenanceRequests.size})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                    }

                    if (detail.maintenanceRequests.isEmpty()) {
                        item {
                            Text("No maintenance requests.", fontSize = 13.sp, color = AppColors.TextSecondary)
                        }
                    } else {
                        items(detail.maintenanceRequests) { req ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = AppColors.Surface,
                                border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(req.title, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                                        Text(req.status, fontSize = 12.sp, color = AppColors.PrimaryGreen, fontWeight = FontWeight.SemiBold)
                                    }
                                    if (req.description.isNotBlank()) {
                                        Text(req.description, fontSize = 12.sp, color = AppColors.TextSecondary)
                                    }
                                    Text("Reported: ${req.createdAt}", fontSize = 11.sp, color = AppColors.TextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog && detail != null) {
        EditTenantDialog(
            detail = detail,
            isSubmitting = isSubmitting,
            onDismiss = { showEditDialog = false },
            onSave = { name, phone, email, rent, deposit, onErr ->
                val lid = detail.leaseId.toIntOrNull() ?: 0
                val tid = detail.id.toIntOrNull() ?: 0
                onUpdateTenant(lid, tid, name, phone, email, rent, deposit, {
                    showEditDialog = false
                    Toast.makeText(context, "Tenant updated!", Toast.LENGTH_SHORT).show()
                }, onErr)
            }
        )
    }

    if (showDeleteConfirm && detail != null) {
        AlertDialog(
            onDismissRequest = { if (!isSubmitting) showDeleteConfirm = false },
            containerColor = AppColors.Surface,
            title = { Text("Remove Tenant Assignment?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Are you sure you want to terminate ${detail.name}'s lease for ${detail.propertyName}? The property will be marked Vacant.")
            },
            confirmButton = {
                Button(
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    onClick = {
                        val lid = detail.leaseId.toIntOrNull() ?: 0
                        val tid = detail.id.toIntOrNull() ?: 0
                        onDeleteTenant(lid, tid, {
                            showDeleteConfirm = false
                            Toast.makeText(context, "Tenant assignment removed.", Toast.LENGTH_SHORT).show()
                            onBackClick()
                        }, { err ->
                            Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                        })
                    }
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(enabled = !isSubmitting, onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DetailSectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = AppColors.Surface,
        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
            HorizontalDivider(color = Color(0xFFE5E7EB))
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = AppColors.TextSecondary)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
    }
}

@Composable
private fun EditTenantDialog(
    detail: TenantDetail,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, Double, (String) -> Unit) -> Unit
) {
    var name by remember { mutableStateOf(detail.name) }
    var phone by remember { mutableStateOf(detail.phone.filter { it.isDigit() }.takeLast(10)) }
    var email by remember { mutableStateOf(detail.email) }
    var rent by remember { mutableStateOf(detail.monthlyRent.toInt().toString()) }
    var deposit by remember { mutableStateOf(detail.depositAmount.toInt().toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = AppColors.Surface,
        title = { Text("Edit Tenant Details", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("Phone (10 digits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                OutlinedTextField(
                    value = rent,
                    onValueChange = { rent = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Monthly Rent (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = deposit,
                    onValueChange = { deposit = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Security Deposit (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg!!, color = Color(0xFFD32F2F), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryGreen),
                onClick = {
                    val r = rent.toDoubleOrNull() ?: 0.0
                    val d = deposit.toDoubleOrNull() ?: 0.0
                    if (name.isBlank() || phone.length != 10 || !email.contains("@") || r <= 0) {
                        errorMsg = "Please enter valid name, 10-digit phone, email, and rent."
                    } else {
                        onSave(name, phone, email, r, d) { err -> errorMsg = err }
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(enabled = !isSubmitting, onClick = onDismiss) { Text("Cancel") }
        }
    )
}
