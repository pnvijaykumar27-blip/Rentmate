package com.smamove.rentmate.view

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.smamove.rentmate.components.AppBottomNavigation
import com.smamove.rentmate.components.AppButton
import com.smamove.rentmate.components.AppTopHeader
import com.smamove.rentmate.data.remote.ApiClient
import com.smamove.rentmate.model.InvitationInfo
import com.smamove.rentmate.model.Property
import com.smamove.rentmate.model.Tenant
import com.smamove.rentmate.model.TenantSummary
import com.smamove.rentmate.model.UserRole
import com.smamove.rentmate.utils.AppColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantListScreen(
    tenants: List<Tenant>,
    summary: TenantSummary = TenantSummary(),
    availableProperties: List<Property> = emptyList(),
    isLoading: Boolean = false,
    isSubmitting: Boolean = false,
    errorMessage: String? = null,
    generatedInvitation: InvitationInfo? = null,
    onRefresh: (search: String?, status: String?) -> Unit = { _, _ -> },
    onAddTenant: (
        name: String,
        phone: String,
        email: String,
        propertyId: Int,
        monthlyRent: Double,
        securityDeposit: Double,
        moveInDate: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onGenerateInvitation: (propertyId: Int, onError: (String) -> Unit) -> Unit = { _, _ -> },
    onClearInvitation: () -> Unit = {},
    onTenantClick: (Tenant) -> Unit = {},
    onBackClick: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("All") }
    var showAddTenantDialog by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }

    val vacantProperties = remember(availableProperties) {
        availableProperties.filter {
            !it.isDemo && it.status.equals("Vacant", ignoreCase = true) && it.id.toIntOrNull() != null
        }
    }

    val filteredTenants = remember(tenants, searchQuery, selectedStatus) {
        tenants.filter { t ->
            val matchesSearch = searchQuery.isBlank() ||
                t.name.contains(searchQuery, ignoreCase = true) ||
                t.phone.contains(searchQuery, ignoreCase = true) ||
                t.propertyDetails.contains(searchQuery, ignoreCase = true)
            val matchesStatus = selectedStatus == "All" || t.status.equals(selectedStatus, ignoreCase = true)
            matchesSearch && matchesStatus
        }
    }

    Scaffold(
        containerColor = AppColors.Background,
        bottomBar = {
            AppBottomNavigation(
                currentRoute = "tenants",
                userRole = UserRole.LANDLORD,
                onNavigate = onNavigate
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                AppTopHeader(onBackClick = onBackClick)
                Spacer(modifier = Modifier.height(8.dp))
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tenants",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary
                            )
                            Text(
                                text = "Manage active leases, rent status & invitations.",
                                fontSize = 14.sp,
                                color = AppColors.TextSecondary
                            )
                        }
                        IconButton(onClick = { onRefresh(searchQuery, selectedStatus) }) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Refresh Tenants",
                                tint = AppColors.PrimaryGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Summary Banner
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = AppColors.Secondary,
                        border = BorderStroke(1.dp, AppColors.MintBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SummaryStatItem(
                                label = "Active",
                                value = "${if (summary.totalActive > 0) summary.totalActive else tenants.size}",
                                color = AppColors.TextPrimary
                            )
                            SummaryStatItem(
                                label = "Paid",
                                value = "${if (summary.totalActive > 0) summary.paidCount else tenants.count { it.status.equals("Paid", true) }}",
                                color = Color(0xFF079B68)
                            )
                            SummaryStatItem(
                                label = "Pending",
                                value = "${if (summary.totalActive > 0) summary.pendingCount else tenants.count { it.status.equals("Pending", true) }}",
                                color = Color(0xFFE67E22)
                            )
                            SummaryStatItem(
                                label = "Overdue",
                                value = "${if (summary.totalActive > 0) summary.overdueCount else tenants.count { it.status.equals("Overdue", true) }}",
                                color = Color(0xFFD32F2F)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search by name, phone or property...", fontSize = 14.sp) },
                        leadingIcon = {
                            Icon(Icons.Outlined.Search, contentDescription = null, tint = AppColors.TextSecondary)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.PrimaryGreen,
                            unfocusedBorderColor = Color(0xFFE5E7EB)
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Status Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("All", "Paid", "Pending", "Overdue").forEach { status ->
                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = { selectedStatus = status },
                                label = { Text(status, fontSize = 13.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AppColors.PrimaryGreen,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showAddTenantDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryGreen)
                        ) {
                            Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Tenant", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = { showInviteDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, AppColors.PrimaryGreen)
                        ) {
                            Icon(
                                Icons.Outlined.QrCode2,
                                contentDescription = null,
                                tint = AppColors.PrimaryGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Invite Code", color = AppColors.PrimaryGreen, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFEBEE),
                            border = BorderStroke(1.dp, Color(0xFFEF9A9A))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = errorMessage,
                                    color = Color(0xFFC62828),
                                    fontSize = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { onRefresh(searchQuery, selectedStatus) }) {
                                    Text("Retry", color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            if (isLoading && filteredTenants.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AppColors.PrimaryGreen)
                    }
                }
            } else if (filteredTenants.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = AppColors.Surface,
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PeopleOutline,
                                contentDescription = null,
                                tint = AppColors.TextSecondary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No Tenants Found",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap \"Add Tenant\" to assign a tenant to a vacant property or generate an invite code.",
                                fontSize = 13.sp,
                                color = AppColors.TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredTenants, key = { "${it.id}_${it.leaseId}" }) { tenant ->
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                        TenantCard(tenant = tenant, onClick = { onTenantClick(tenant) })
                    }
                }
            }
        }
    }

    if (showAddTenantDialog) {
        AddTenantFormDialog(
            vacantProperties = vacantProperties,
            isSubmitting = isSubmitting,
            onDismiss = { showAddTenantDialog = false },
            onSubmit = { name, phone, email, propId, rent, deposit, moveInDate, onErr ->
                onAddTenant(name, phone, email, propId, rent, deposit, moveInDate, {
                    showAddTenantDialog = false
                    Toast.makeText(context, "Tenant added successfully!", Toast.LENGTH_SHORT).show()
                }, onErr)
            }
        )
    }

    if (showInviteDialog) {
        GenerateInvitationDialog(
            vacantProperties = vacantProperties,
            isSubmitting = isSubmitting,
            generatedInvitation = generatedInvitation,
            onGenerate = { propId, onErr -> onGenerateInvitation(propId, onErr) },
            onCopy = { code ->
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("RentMate Invite Code", code))
                Toast.makeText(context, "Invitation code copied: $code", Toast.LENGTH_SHORT).show()
            },
            onShare = { info ->
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "You are invited to join ${info.propertyTitle} on RentMate AI!\nUse Invitation Code: ${info.invitationCode}\nValid until: ${info.expiresAt}"
                    )
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Invitation Code"))
            },
            onDismiss = {
                onClearInvitation()
                showInviteDialog = false
            }
        )
    }
}

@Composable
private fun SummaryStatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = label, fontSize = 12.sp, color = AppColors.TextSecondary)
    }
}

@Composable
fun TenantCard(tenant: Tenant, onClick: () -> Unit) {
    val (badgeBg, badgeText) = when {
        tenant.status.equals("Paid", ignoreCase = true) -> Color(0xFFE8F8F1) to Color(0xFF079B68)
        tenant.status.equals("Overdue", ignoreCase = true) -> Color(0xFFFFEBEE) to Color(0xFFD32F2F)
        else -> Color(0xFFFFF3E0) to Color(0xFFE67E22)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = AppColors.Surface,
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (tenant.profileImage.isNotBlank()) {
                val fullUrl = if (tenant.profileImage.startsWith("http")) tenant.profileImage
                else ApiClient.getBaseUrl().trimEnd('/') + "/" + tenant.profileImage.trimStart('/')
                AsyncImage(
                    model = fullUrl,
                    contentDescription = tenant.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(AppColors.Secondary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tenant.initials,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.PrimaryGreen
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tenant.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = badgeBg
                    ) {
                        Text(
                            text = tenant.status,
                            color = badgeText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = tenant.propertyDetails,
                    fontSize = 13.sp,
                    color = AppColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = tenant.phone,
                        fontSize = 12.sp,
                        color = AppColors.TextSecondary
                    )
                    if (tenant.monthlyRent > 0) {
                        Text(
                            text = "₹${tenant.monthlyRent.toInt()}/mo",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.PrimaryGreen
                        )
                    }
                }
                if (tenant.joiningDate.isNotBlank()) {
                    Text(
                        text = "Joined: ${tenant.joiningDate}",
                        fontSize = 11.sp,
                        color = AppColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = AppColors.TextSecondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTenantFormDialog(
    vacantProperties: List<Property>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        name: String,
        phone: String,
        email: String,
        propertyId: Int,
        monthlyRent: Double,
        securityDeposit: Double,
        moveInDate: String,
        onError: (String) -> Unit
    ) -> Unit
) {
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var selectedProperty by remember { mutableStateOf(vacantProperties.firstOrNull()) }
    var propDropdownExpanded by remember { mutableStateOf(false) }
    var monthlyRent by remember { mutableStateOf("") }
    var securityDeposit by remember { mutableStateOf("") }
    var moveInDate by remember { mutableStateOf(today) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = AppColors.Surface,
        title = {
            Text("Add New Tenant", fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; localError = null },
                    label = { Text("Tenant Full Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }.take(10)
                        phone = digits
                        localError = null
                    },
                    label = { Text("Phone Number (10 digits) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; localError = null },
                    label = { Text("Email Address *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = propDropdownExpanded,
                    onExpandedChange = { propDropdownExpanded = !propDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedProperty?.name ?: "No vacant properties available",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Property *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = propDropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = propDropdownExpanded,
                        onDismissRequest = { propDropdownExpanded = false }
                    ) {
                        vacantProperties.forEach { prop ->
                            DropdownMenuItem(
                                text = { Text("${prop.name} (${prop.rentAmount})") },
                                onClick = {
                                    selectedProperty = prop
                                    propDropdownExpanded = false
                                    val numericRent = prop.rentAmount.filter { it.isDigit() }
                                    if (monthlyRent.isBlank() && numericRent.isNotBlank()) {
                                        monthlyRent = numericRent
                                    }
                                    if (securityDeposit.isBlank() && prop.depositAmount > 0) {
                                        securityDeposit = prop.depositAmount.toInt().toString()
                                    }
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = monthlyRent,
                        onValueChange = { monthlyRent = it.filter { c -> c.isDigit() || c == '.' }; localError = null },
                        label = { Text("Monthly Rent (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = securityDeposit,
                        onValueChange = { securityDeposit = it.filter { c -> c.isDigit() || c == '.' }; localError = null },
                        label = { Text("Deposit (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = moveInDate,
                    onValueChange = { moveInDate = it; localError = null },
                    label = { Text("Move-in Date (YYYY-MM-DD) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!localError.isNullOrBlank()) {
                    Text(
                        text = localError!!,
                        color = Color(0xFFD32F2F),
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryGreen),
                onClick = {
                    val propId = selectedProperty?.id?.toIntOrNull()
                    val rentVal = monthlyRent.toDoubleOrNull() ?: 0.0
                    val depositVal = securityDeposit.toDoubleOrNull() ?: 0.0
                    when {
                        name.trim().length < 2 -> localError = "Enter a valid full name."
                        phone.length != 10 -> localError = "Phone number must be 10 digits."
                        !email.contains("@") -> localError = "Enter a valid email address."
                        propId == null -> localError = "Please select a vacant property."
                        rentVal <= 0 -> localError = "Monthly rent must be greater than 0."
                        moveInDate.isBlank() -> localError = "Move-in date is required."
                        else -> onSubmit(name, phone, email, propId, rentVal, depositVal, moveInDate) { err ->
                            localError = err
                        }
                    }
                }
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text("Save Tenant")
                }
            }
        },
        dismissButton = {
            TextButton(enabled = !isSubmitting, onClick = onDismiss) {
                Text("Cancel", color = AppColors.TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GenerateInvitationDialog(
    vacantProperties: List<Property>,
    isSubmitting: Boolean,
    generatedInvitation: InvitationInfo?,
    onGenerate: (propertyId: Int, onError: (String) -> Unit) -> Unit,
    onCopy: (String) -> Unit,
    onShare: (InvitationInfo) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedProperty by remember { mutableStateOf(vacantProperties.firstOrNull()) }
    var expanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Surface,
        title = { Text("Property Invitation Code", fontWeight = FontWeight.Bold, color = AppColors.TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (generatedInvitation == null) {
                    Text(
                        "Select a vacant property to generate a unique tenant invitation code.",
                        fontSize = 13.sp,
                        color = AppColors.TextSecondary
                    )
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        OutlinedTextField(
                            value = selectedProperty?.name ?: "No vacant properties",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Vacant Property") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            vacantProperties.forEach { prop ->
                                DropdownMenuItem(
                                    text = { Text(prop.name) },
                                    onClick = { selectedProperty = prop; expanded = false }
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = AppColors.Secondary,
                        border = BorderStroke(1.dp, AppColors.MintBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(generatedInvitation.propertyTitle, fontSize = 13.sp, color = AppColors.TextSecondary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = generatedInvitation.invitationCode,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AppColors.PrimaryGreen
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Expires: ${generatedInvitation.expiresAt}", fontSize = 12.sp, color = AppColors.TextSecondary)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onCopy(generatedInvitation.invitationCode) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy")
                        }
                        Button(
                            onClick = { onShare(generatedInvitation) },
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share")
                        }
                    }
                }

                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg!!, color = Color(0xFFD32F2F), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            if (generatedInvitation == null) {
                Button(
                    enabled = !isSubmitting && selectedProperty?.id?.toIntOrNull() != null,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryGreen),
                    onClick = {
                        selectedProperty?.id?.toIntOrNull()?.let { pid ->
                            onGenerate(pid) { err -> errorMsg = err }
                        }
                    }
                ) {
                    Text("Generate Code")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = AppColors.TextSecondary)
            }
        }
    )
}
