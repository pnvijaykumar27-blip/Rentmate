package com.smamove.rentmate.view

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import com.smamove.rentmate.model.Property
import com.smamove.rentmate.model.UserRole
import com.smamove.rentmate.utils.AppColors
import com.smamove.rentmate.utils.LocationHelper
import kotlinx.coroutines.launch

@Composable
fun PropertyListScreen(
    properties: List<Property>,
    onBackClick: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var locationFilterCity by remember { mutableStateOf<String?>(null) }
    var isLocating by remember { mutableStateOf(false) }
    var locationMessage by remember { mutableStateOf<String?>(null) }

    // Execute location acquisition
    val detectLocation: () -> Unit = {
        coroutineScope.launch {
            isLocating = true
            locationMessage = null

            if (!LocationHelper.isGpsEnabled(context)) {
                isLocating = false
                locationMessage = "GPS is turned off. Please enable device location."
                Toast.makeText(context, locationMessage, Toast.LENGTH_SHORT).show()
                return@launch
            }

            val result = LocationHelper.getCurrentLocation(context)
            isLocating = false

            if (result.isSuccess) {
                val loc = result.getOrNull()
                if (loc != null && loc.city.isNotBlank()) {
                    locationFilterCity = loc.city
                    locationMessage = "Searching near: ${loc.area.ifBlank { loc.city }}"
                } else if (loc != null) {
                    locationMessage = "Location detected: ${String.format("%.4f, %.4f", loc.latitude, loc.longitude)}"
                }
            } else {
                locationMessage = result.exceptionOrNull()?.message ?: "Failed to get current location."
                Toast.makeText(context, locationMessage, Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Permission launcher for Location Access
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            detectLocation()
        } else {
            locationMessage = "Location permission denied."
            Toast.makeText(context, locationMessage, Toast.LENGTH_SHORT).show()
        }
    }

    val onUseCurrentLocationClick = {
        if (LocationHelper.hasLocationPermission(context)) {
            detectLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Filter properties based on search query or detected location
    val filteredProperties = properties.filter { prop ->
        val matchesQuery = searchQuery.isBlank() ||
                prop.name.contains(searchQuery, ignoreCase = true) ||
                prop.address.contains(searchQuery, ignoreCase = true)

        val matchesCity = locationFilterCity.isNullOrBlank() ||
                prop.address.contains(locationFilterCity!!, ignoreCase = true) ||
                prop.name.contains(locationFilterCity!!, ignoreCase = true)

        matchesQuery && matchesCity
    }

    val totalCount = properties.size
    val occupiedCount = properties.count { it.status.equals("Occupied", ignoreCase = true) }
    val vacantCount = properties.count { it.status.equals("Vacant", ignoreCase = true) }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            AppBottomNavigation(
                currentRoute = "properties",
                userRole = UserRole.LANDLORD,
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
                    text = "Properties",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Your real-time rental portfolio",
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Location Search & "Use Current Location" Row
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by building, area, city...", fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.PrimaryGreen,
                        unfocusedBorderColor = AppColors.BorderLight,
                        focusedContainerColor = Color(0xFFF9FAFB),
                        unfocusedContainerColor = Color(0xFFF9FAFB)
                    ),
                    leadingIcon = {
                        Icon(imageVector = Icons.Outlined.Search, contentDescription = null, tint = AppColors.TextMuted)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(imageVector = Icons.Outlined.Clear, contentDescription = "Clear", tint = AppColors.TextMuted)
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // "Use Current Location" Button & Active Filter Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onUseCurrentLocationClick,
                        enabled = !isLocating,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFEFFDF5),
                            contentColor = AppColors.PrimaryGreen
                        ),
                        border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        if (isLocating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = AppColors.PrimaryGreen,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Locating...", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Use Current Location", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (locationFilterCity != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFDCFCE7),
                            border = BorderStroke(1.dp, Color(0xFF86EFAC))
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Near: $locationFilterCity",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.PrimaryGreenDark
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = { locationFilterCity = null },
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear location filter",
                                        tint = AppColors.PrimaryGreenDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PropertySummaryChip(label = "Total", count = totalCount.toString(), modifier = Modifier.weight(1f))
                    PropertySummaryChip(label = "Occupied", count = occupiedCount.toString(), isHighlighted = true, modifier = Modifier.weight(1f))
                    PropertySummaryChip(label = "Vacant", count = vacantCount.toString(), modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Section header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "All properties",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                    Text(
                        text = "Showing ${filteredProperties.size} of $totalCount",
                        fontSize = 13.sp,
                        color = AppColors.TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (filteredProperties.isEmpty()) {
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
                            Icon(
                                imageVector = Icons.Outlined.Home,
                                contentDescription = null,
                                tint = AppColors.TextMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (locationFilterCity != null) "No properties found in $locationFilterCity." else "No properties match your filter.",
                                fontSize = 14.sp,
                                color = AppColors.TextSecondary
                            )
                            if (locationFilterCity != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                TextButton(onClick = { locationFilterCity = null }) {
                                    Text("Clear Location Filter", color = AppColors.PrimaryGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        filteredProperties.forEach { property ->
                            PropertyCard(property = property, onClick = { /* Detail */ })
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                AppButton(
                    text = "Add New Property",
                    onClick = { /* Add Property */ },
                    icon = Icons.Outlined.Add
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun PropertySummaryChip(
    label: String,
    count: String,
    isHighlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) Color(0xFFEFFDF5) else Color(0xFFF9FAFB)
        ),
        border = BorderStroke(1.dp, if (isHighlighted) Color(0xFFBBF7D0) else AppColors.BorderLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (isHighlighted) AppColors.PrimaryGreen else AppColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = AppColors.TextSecondary
            )
        }
    }
}

@Composable
private fun PropertyCard(
    property: Property,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, AppColors.BorderLight)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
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

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = property.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = property.address,
                    fontSize = 12.sp,
                    color = AppColors.TextSecondary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = property.rentAmount,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.PrimaryGreen
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                StatusBadge(status = property.status)
                Spacer(modifier = Modifier.height(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = AppColors.TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
