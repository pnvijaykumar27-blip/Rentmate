package com.smamove.rentmate.view

import android.Manifest
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.smamove.rentmate.components.AppBottomNavigation
import com.smamove.rentmate.components.AppOutlinedButton
import com.smamove.rentmate.components.AppTopHeader
import com.smamove.rentmate.components.StatusBadge
import com.smamove.rentmate.data.remote.ApiClient
import com.smamove.rentmate.model.User
import com.smamove.rentmate.model.UserRole
import com.smamove.rentmate.utils.AppColors
import com.smamove.rentmate.utils.ImageHelper
import com.smamove.rentmate.utils.LocationHelper
import com.smamove.rentmate.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: User,
    authViewModel: AuthViewModel = viewModel(),
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val isAuthLoading by authViewModel.isLoading.collectAsState()
    val authErrorMessage by authViewModel.errorMessage.collectAsState()
    val authSuccessMessage by authViewModel.successMessage.collectAsState()

    var isLocating by remember { mutableStateOf(false) }
    var locationStatusMessage by remember { mutableStateOf<String?>(null) }
    var isLocationError by remember { mutableStateOf(false) }

    var showPhotoOptionsDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showEditLocationDialog by remember { mutableStateOf(false) }

    // Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val part = ImageHelper.uriToMultipart(context, uri, "photo")
                if (part != null) {
                    val uploadResult = authViewModel.uploadProfilePhoto(part)
                    if (uploadResult.isFailure) {
                        Toast.makeText(context, "Photo upload failed: ${uploadResult.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Failed to read selected image.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Function to acquire location and upload to backend
    val requestAndSaveLocation: () -> Unit = {
        coroutineScope.launch {
            isLocating = true
            locationStatusMessage = null
            isLocationError = false

            if (!LocationHelper.isGpsEnabled(context)) {
                isLocating = false
                isLocationError = true
                locationStatusMessage = "GPS is disabled. Please turn on device location services and try again."
                return@launch
            }

            val result = LocationHelper.getCurrentLocation(context)
            isLocating = false

            if (result.isSuccess) {
                val loc = result.getOrNull()
                if (loc != null) {
                    val updateResult = authViewModel.updateLocation(
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        city = loc.city,
                        area = loc.area,
                        address = loc.address
                    )
                    if (updateResult.isSuccess) {
                        isLocationError = false
                        locationStatusMessage = "Location synchronized: ${loc.area.ifBlank { loc.city }}"
                    } else {
                        isLocationError = true
                        locationStatusMessage = updateResult.exceptionOrNull()?.message ?: "Failed to save location to server."
                    }
                }
            } else {
                isLocationError = true
                locationStatusMessage = result.exceptionOrNull()?.message ?: "Failed to retrieve current coordinates."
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
            requestAndSaveLocation()
        } else {
            isLocationError = true
            locationStatusMessage = "Location permission denied. Please grant location access in device Settings or enter manually."
        }
    }

    val onUseCurrentLocationClick = {
        if (LocationHelper.hasLocationPermission(context)) {
            requestAndSaveLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            AppBottomNavigation(
                currentRoute = "profile",
                userRole = user.role,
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
            AppTopHeader()

            Spacer(modifier = Modifier.height(8.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "My Profile",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Your rental, profile photo, and location details.",
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Profile Photo & Name Section
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Circular Profile Photo with Camera Badge
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clickable { showPhotoOptionsDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        val profileUrl = user.getFullProfileImageUrl(ApiClient.getBaseUrl())
                        if (profileUrl.isNotBlank()) {
                            SubcomposeAsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(profileUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Profile Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, AppColors.PrimaryGreen, CircleShape),
                                loading = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            color = AppColors.PrimaryGreen,
                                            strokeWidth = 2.dp
                                        )
                                    }
                                },
                                error = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0xFFEFFDF5)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (user.name.contains(" ")) {
                                                "${user.name.first()}${user.name.split(" ").last().first()}"
                                            } else user.name.take(2).uppercase().ifBlank { "RM" },
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.PrimaryGreen
                                        )
                                    }
                                }
                            )
                        } else {
                            // Initials Avatar
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEFFDF5))
                                    .border(2.dp, AppColors.LightGreenBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (user.name.contains(" ")) {
                                        "${user.name.first()}${user.name.split(" ").last().first()}"
                                    } else user.name.take(2).uppercase().ifBlank { "RM" },
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.PrimaryGreen
                                )
                            }
                        }

                        // Circular Camera Edit Badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(AppColors.PrimaryGreen)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = "Edit Photo",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.name.ifBlank { "User" },
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusBadge(status = if (user.role == UserRole.LANDLORD) "Landlord" else "Tenant")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Edit Photo",
                                fontSize = 12.sp,
                                color = AppColors.PrimaryGreen,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable { showPhotoOptionsDialog = true }
                            )
                        }
                    }
                }

                // Status & Feedback Banners
                if (authErrorMessage != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    StatusBanner(message = authErrorMessage ?: "", isError = true)
                }

                if (authSuccessMessage != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    StatusBanner(message = authSuccessMessage ?: "", isError = false)
                }

                if (locationStatusMessage != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    StatusBanner(message = locationStatusMessage ?: "", isError = isLocationError)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Location Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, AppColors.BorderLight)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEFFDF5)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = AppColors.PrimaryGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Current Location",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AppColors.TextPrimary
                                    )
                                    Text(
                                        text = if (user.city.isNotBlank()) "${user.area.ifBlank { "" }} ${user.city}".trim() else "Location not set",
                                        fontSize = 12.sp,
                                        color = AppColors.TextSecondary
                                    )
                                }
                            }

                            TextButton(onClick = { showEditLocationDialog = true }) {
                                Text("Edit", fontSize = 13.sp, color = AppColors.PrimaryGreen, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (user.address.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = user.address,
                                fontSize = 13.sp,
                                color = AppColors.TextPrimary,
                                lineHeight = 18.sp
                            )
                        }

                        if (user.latitude != null && user.longitude != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Coordinates: ${String.format("%.4f, %.4f", user.latitude, user.longitude)}",
                                fontSize = 11.sp,
                                color = AppColors.TextMuted
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Use Current Location Button
                        Button(
                            onClick = onUseCurrentLocationClick,
                            enabled = !isLocating && !isAuthLoading,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFEFFDF5),
                                contentColor = AppColors.PrimaryGreen
                            ),
                            border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            if (isLocating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = AppColors.PrimaryGreen,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Detecting GPS Location...", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.MyLocation,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Use Current Location (GPS)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Contact Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, AppColors.BorderLight)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Email", fontSize = 14.sp, color = AppColors.TextSecondary)
                            Text(user.email.ifBlank { "Not provided" }, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Phone", fontSize = 14.sp, color = AppColors.TextSecondary)
                            Text(user.phone.ifBlank { "Not provided" }, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Rental Property Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFFDF5))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = user.propertyName.ifBlank { if (user.role == UserRole.LANDLORD) "Portfolio Management" else "No Property Assigned" },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = user.unitDetails.ifBlank { if (user.role == UserRole.LANDLORD) "Property Owner / Manager" else "No active unit lease" },
                            fontSize = 13.sp,
                            color = AppColors.TextSecondary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Monthly rent", fontSize = 13.sp, color = AppColors.TextSecondary)
                            Text(user.monthlyRent.ifBlank { "₹0" }, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Lease ends", fontSize = 13.sp, color = AppColors.TextSecondary)
                            Text(user.leaseEnds.ifBlank { "No active lease" }, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Landlord", fontSize = 13.sp, color = AppColors.TextSecondary)
                            Text(user.landlordName.ifBlank { "Not Assigned" }, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Menu items
                ProfileMenuItem(label = "Edit Profile", onClick = { showEditProfileDialog = true })
                HorizontalDivider(color = AppColors.BorderLight)

                ProfileMenuItem(label = "AI Rental Price Prediction", onClick = { onNavigate("rental_prediction") })
                HorizontalDivider(color = AppColors.BorderLight)

                ProfileMenuItem(label = "Settings", onClick = onSettingsClick)
                HorizontalDivider(color = AppColors.BorderLight)

                ProfileMenuItem(label = "Help & Support", onClick = {
                    Toast.makeText(context, "RentMate AI Support: support@rentmate.ai", Toast.LENGTH_SHORT).show()
                })

                Spacer(modifier = Modifier.height(28.dp))

                AppOutlinedButton(
                    text = "Log Out",
                    onClick = onLogoutClick
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Photo Selection Options Dialog
    if (showPhotoOptionsDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoOptionsDialog = false },
            title = {
                Text(text = "Profile Photo", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select a new profile photo from your gallery or remove the existing one.")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPhotoOptionsDialog = false
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryGreen)
                ) {
                    Icon(imageVector = Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Choose from Gallery")
                }
            },
            dismissButton = {
                if (user.profileImage.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            showPhotoOptionsDialog = false
                            coroutineScope.launch {
                                authViewModel.removeProfilePhoto()
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                    ) {
                        Icon(imageVector = Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Remove Photo")
                    }
                }
            }
        )
    }

    // Edit Profile Dialog
    if (showEditProfileDialog) {
        EditProfileDialog(
            user = user,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, phone, city, area, address ->
                showEditProfileDialog = false
                coroutineScope.launch {
                    authViewModel.updateProfile(name, phone, city, area, address)
                }
            }
        )
    }

    // Edit Location Dialog
    if (showEditLocationDialog) {
        EditLocationDialog(
            user = user,
            onDismiss = { showEditLocationDialog = false },
            onUseGps = {
                showEditLocationDialog = false
                onUseCurrentLocationClick()
            },
            onSave = { city, area, address ->
                showEditLocationDialog = false
                coroutineScope.launch {
                    authViewModel.updateLocation(
                        latitude = user.latitude,
                        longitude = user.longitude,
                        city = city,
                        area = area,
                        address = address
                    )
                }
            }
        )
    }
}

@Composable
private fun StatusBanner(message: String, isError: Boolean) {
    Surface(
        color = if (isError) Color(0xFFFEF2F2) else Color(0xFFF0FDF4),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isError) Color(0xFFFECACA) else Color(0xFFBBF7D0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = if (isError) Color(0xFFDC2626) else AppColors.PrimaryGreen,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                fontSize = 12.sp,
                color = if (isError) Color(0xFF991B1B) else Color(0xFF166534),
                lineHeight = 16.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun EditProfileDialog(
    user: User,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, city: String, area: String, address: String) -> Unit
) {
    var name by remember { mutableStateOf(user.name) }
    var phone by remember { mutableStateOf(user.phone) }
    var city by remember { mutableStateOf(user.city) }
    var area by remember { mutableStateOf(user.area) }
    var address by remember { mutableStateOf(user.address) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Edit Profile", fontWeight = FontWeight.Bold, fontSize = 18.sp)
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
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("City") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it },
                    label = { Text("Area / Neighborhood") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Full Address") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, phone, city, area, address) },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryGreen)
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun EditLocationDialog(
    user: User,
    onDismiss: () -> Unit,
    onUseGps: () -> Unit,
    onSave: (city: String, area: String, address: String) -> Unit
) {
    var city by remember { mutableStateOf(user.city) }
    var area by remember { mutableStateOf(user.area) }
    var address by remember { mutableStateOf(user.address) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Edit Location", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onUseGps,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEFFDF5),
                        contentColor = AppColors.PrimaryGreen
                    ),
                    border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Auto-detect GPS Location", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("City") },
                    placeholder = { Text("e.g. Pune, Mumbai, Bangalore") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = area,
                    onValueChange = { area = it },
                    label = { Text("Area / Neighborhood") },
                    placeholder = { Text("e.g. Baner, Wakad, Indiranagar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Full Street Address") },
                    placeholder = { Text("e.g. Flat 204, Green Residency, Baner Road") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(city, area, address) },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryGreen)
            ) {
                Text("Save Location")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ProfileMenuItem(
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.TextPrimary
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = AppColors.TextMuted,
            modifier = Modifier.size(22.dp)
        )
    }
}
