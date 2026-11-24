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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
    val localPhotoState by authViewModel.profileImageState.collectAsState()
    val profileUrl = user.getFullProfileImageUrl(ApiClient.getBaseUrl())
    val activePhotoModel: String? = when {
        localPhotoState.isNotBlank() -> localPhotoState
        profileUrl.isNotBlank() -> profileUrl
        user.profileImage.isNotBlank() -> user.profileImage
        else -> null
    }

    var isLocating by remember { mutableStateOf(false) }
    var locationStatusMessage by remember { mutableStateOf<String?>(null) }
    var isLocationError by remember { mutableStateOf(false) }

    var showPhotoOptionsDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showEditLocationDialog by remember { mutableStateOf(false) }

    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var isUploadingPhoto by remember { mutableStateOf(false) }

    // Android Image Selection Launcher (GetContent image/*)
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                isUploadingPhoto = true
                val result = authViewModel.updateProfilePhotoFromUri(context, uri)
                isUploadingPhoto = false
                if (result.isSuccess) {
                    Toast.makeText(context, "Profile photo updated successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    val errorMsg = result.exceptionOrNull()?.localizedMessage ?: "Failed to save photo"
                    Toast.makeText(context, "Failed to update photo: $errorMsg", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Android Camera Capture Launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success && tempCameraUri != null) {
            val uri = tempCameraUri!!
            coroutineScope.launch {
                isUploadingPhoto = true
                val result = authViewModel.updateProfilePhotoFromUri(context, uri)
                isUploadingPhoto = false
                if (result.isSuccess) {
                    Toast.makeText(context, "Profile photo captured successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    val errorMsg = result.exceptionOrNull()?.localizedMessage ?: "Failed to save photo"
                    Toast.makeText(context, "Failed to update photo: $errorMsg", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Camera Permission Launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            try {
                val uri = ImageHelper.getTempCameraUri(context)
                tempCameraUri = uri
                cameraLauncher.launch(uri)
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to start camera: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Camera permission is required to capture a photo.", Toast.LENGTH_SHORT).show()
        }
    }

    val launchCamera: () -> Unit = {
        val permissionCheck = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        )
        if (permissionCheck == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            try {
                val uri = ImageHelper.getTempCameraUri(context)
                tempCameraUri = uri
                cameraLauncher.launch(uri)
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to start camera: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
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
        containerColor = MaterialTheme.colorScheme.background,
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
                            .clickable { if (!isUploadingPhoto) showPhotoOptionsDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        val photoData: Any? = when {
                            activePhotoModel == null -> null
                            activePhotoModel.startsWith("/") -> java.io.File(activePhotoModel)
                            else -> activePhotoModel
                        }

                        if (photoData != null) {
                            SubcomposeAsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(photoData)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Profile Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                loading = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            color = MaterialTheme.colorScheme.primary,
                                            strokeWidth = 2.dp
                                        )
                                    }
                                },
                                error = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.secondaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Person,
                                            contentDescription = "Default Profile",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(40.dp)
                                        )
                                    }
                                }
                            )
                        } else {
                            // Default Profile Icon when no photo is selected
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .border(2.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = "Default Profile",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }

                        // Progress Spinner Overlay during photo upload
                        if (isUploadingPhoto) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.45f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            }
                        }

                        // Circular Camera Edit Badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                .clickable { if (!isUploadingPhoto) showPhotoOptionsDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = "Edit Photo",
                                tint = MaterialTheme.colorScheme.onPrimary,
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
                                color = AppColors.Primary,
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
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(AppColors.Secondary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = AppColors.Primary,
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
                                Text("Edit", fontSize = 13.sp, color = AppColors.Primary, fontWeight = FontWeight.Bold)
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
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.Secondary,
                                contentColor = AppColors.PrimaryDark
                            ),
                            border = BorderStroke(1.dp, AppColors.MintBorder),
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            if (isLocating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = AppColors.Primary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Detecting GPS Location...", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.MyLocation,
                                    contentDescription = null,
                                    tint = AppColors.Primary,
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
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = AppColors.Secondary,
                    border = BorderStroke(1.dp, AppColors.MintBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = user.propertyName.ifBlank { if (user.role == UserRole.LANDLORD) "Portfolio Management" else "No Property Assigned" },
                            fontSize = 17.sp,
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
                            Text(user.monthlyRent.ifBlank { "₹0" }, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.PrimaryDark)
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
                HorizontalDivider(color = AppColors.CardBorder)

                ProfileMenuItem(label = "AI Rental Price Prediction", onClick = { onNavigate("rental_prediction") })
                HorizontalDivider(color = AppColors.CardBorder)

                ProfileMenuItem(label = "Settings", onClick = onSettingsClick)
                HorizontalDivider(color = AppColors.CardBorder)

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
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Take a new photo with camera, select from gallery, or remove current picture.",
                        fontSize = 13.sp,
                        color = AppColors.TextSecondary
                    )

                    Button(
                        onClick = {
                            showPhotoOptionsDialog = false
                            launchCamera()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Take Photo with Camera")
                    }

                    Button(
                        onClick = {
                            showPhotoOptionsDialog = false
                            galleryLauncher.launch("image/*")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Choose from Gallery")
                    }

                    if (activePhotoModel != null) {
                        OutlinedButton(
                            onClick = {
                                showPhotoOptionsDialog = false
                                coroutineScope.launch {
                                    isUploadingPhoto = true
                                    val result = authViewModel.removeProfilePhoto(context)
                                    isUploadingPhoto = false
                                    if (result.isSuccess) {
                                        Toast.makeText(context, "Profile photo removed.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Failed to remove photo.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Remove Photo")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPhotoOptionsDialog = false }) {
                    Text("Cancel", color = AppColors.TextSecondary)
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
        color = if (isError) AppColors.ErrorBg else AppColors.Secondary,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isError) AppColors.ErrorBorder else AppColors.MintBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = if (isError) AppColors.Error else AppColors.Primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                fontSize = 12.sp,
                color = if (isError) AppColors.Error else AppColors.PrimaryDark,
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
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
                        containerColor = AppColors.Secondary,
                        contentColor = AppColors.PrimaryDark
                    ),
                    border = BorderStroke(1.dp, AppColors.MintBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Outlined.MyLocation, contentDescription = null, tint = AppColors.Primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Auto-detect GPS Location", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Quick Predefined Chennai Hubs:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(LocationHelper.CHENNAI_PREDEFINED_LOCATIONS) { loc ->
                        val isSelected = area.equals(loc.locality, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                            modifier = Modifier.clickable {
                                city = "Chennai"
                                area = loc.locality
                                address = "${loc.locality}, Chennai"
                            }
                        ) {
                            Text(
                                text = loc.locality,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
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
