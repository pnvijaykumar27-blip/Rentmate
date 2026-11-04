package com.smamove.rentmate.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smamove.rentmate.data.local.TokenManager
import com.smamove.rentmate.data.remote.dto.PredictionHistoryItemDto
import com.smamove.rentmate.data.remote.dto.RentPredictionRequest
import com.smamove.rentmate.data.remote.dto.RentalPredictionData
import com.smamove.rentmate.utils.AppColors
import com.smamove.rentmate.viewmodel.RentalPredictionViewModel
import kotlinx.coroutines.launch

private val ThemeGreen = Color(0xFF16A34A)
private val ThemeGreenDark = Color(0xFF15803D)
private val ThemeGreenLight = Color(0xFFDCFCE7)
private val ThemeGreenBg = Color(0xFFF0FDF4)
private val ThemeGreenBorder = Color(0xFF86EFAC)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RentalPricePredictionScreen(
    viewModel: RentalPredictionViewModel,
    onBackClick: () -> Unit,
    onNavigate: ((String) -> Unit)? = null
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val predictionResult by viewModel.predictionResult.collectAsState()
    val predictionHistory by viewModel.predictionHistory.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    // Form interactive state
    var selectedCity by remember { mutableStateOf("Pune") }
    var locality by remember { mutableStateOf("Baner") }
    var selectedPropertyType by remember { mutableStateOf("Apartment") }
    var selectedBhk by remember { mutableIntStateOf(2) }
    var selectedBathrooms by remember { mutableIntStateOf(2) }
    var areaSqFtText by remember { mutableStateOf("1150") }
    var propertyAgeText by remember { mutableStateOf("3") }
    var selectedFurnishing by remember { mutableStateOf("Semi-Furnished") }
    var selectedParking by remember { mutableStateOf("Covered") }

    val availableAmenities = remember {
        listOf("Lift", "Gym", "Swimming Pool", "Security", "Clubhouse", "Power Backup", "Garden")
    }
    val selectedAmenities = remember {
        mutableStateListOf("Lift", "Power Backup", "Security", "Gym")
    }

    var localValidationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadHistory()
    }

    val executePrediction = {
        localValidationError = null
        viewModel.clearState()

        val currentToken = TokenManager.getToken()?.trim()
        val area = areaSqFtText.toDoubleOrNull() ?: 0.0
        val age = propertyAgeText.toIntOrNull() ?: 3

        if (currentToken.isNullOrBlank()) {
            localValidationError = "Authentication required (401): Please log in with your RentMate account to calculate rental estimates."
        } else if (locality.isBlank()) {
            localValidationError = "Please enter a locality or neighborhood."
        } else if (area < 100 || area > 20000) {
            localValidationError = "Built-up area must be between 100 and 20,000 sq ft."
        } else if (age < 0 || age > 100) {
            localValidationError = "Property age must be between 0 and 100 years."
        } else {
            coroutineScope.launch {
                val request = RentPredictionRequest(
                    city = selectedCity,
                    locality = locality.trim(),
                    propertyType = selectedPropertyType,
                    bhk = selectedBhk,
                    bathrooms = selectedBathrooms,
                    areaSqft = area,
                    furnishing = selectedFurnishing,
                    parking = selectedParking,
                    amenities = selectedAmenities.toList(),
                    propertyAge = age,
                    token = currentToken
                )
                viewModel.predictRent(request)
            }
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "AI Rental Price Prediction",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = AppColors.TextPrimary
                        )
                    }
                },
                actions = {
                    RfAiIconButton(modifier = Modifier.padding(end = 8.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Intelligent Valuation Hero Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ThemeGreenBg,
                border = BorderStroke(1.dp, ThemeGreenBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ThemeGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Analytics,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Intelligent Valuation Engine",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Text(
                            text = "Predict monthly market rent based on property features, locality, and amenities.",
                            fontSize = 12.sp,
                            color = AppColors.TextSecondary,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 1. City Selection
            SectionLabel(title = "City")
            Spacer(modifier = Modifier.height(8.dp))
            val cities = listOf("Pune", "Mumbai", "Bangalore", "Delhi", "Hyderabad", "Chennai", "Kolkata")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(cities) { city ->
                    val isSelected = selectedCity.equals(city, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) ThemeGreen else Color(0xFFF9FAFB))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) ThemeGreen else Color(0xFFE5E7EB),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedCity = city }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = city,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else AppColors.TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 2. Locality Input
            SectionLabel(title = "Locality / Neighborhood")
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = locality,
                onValueChange = { locality = it },
                placeholder = { Text("e.g. Baner, Wakad, Indiranagar, Andheri West", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ThemeGreen,
                    unfocusedBorderColor = Color(0xFFE5E7EB),
                    focusedContainerColor = Color(0xFFF9FAFB),
                    unfocusedContainerColor = Color(0xFFF9FAFB)
                ),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = ThemeGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 3. Property Type Selection
            SectionLabel(title = "Property Type")
            Spacer(modifier = Modifier.height(8.dp))
            val propertyTypes = listOf("Apartment", "Independent House", "Villa", "Studio Apartment")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                propertyTypes.forEach { propType ->
                    val isSelected = selectedPropertyType.equals(propType, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) ThemeGreen else Color(0xFFF9FAFB))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) ThemeGreen else Color(0xFFE5E7EB),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedPropertyType = propType }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = propType,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else AppColors.TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 4. Bedrooms (BHK) & Bathrooms Selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Bedrooms / BHK
                Column(modifier = Modifier.weight(1f)) {
                    SectionLabel(title = "Bedrooms (BHK)")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1, 2, 3, 4).forEach { bhk ->
                            val isSelected = selectedBhk == bhk
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) ThemeGreen else Color(0xFFF9FAFB))
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) ThemeGreen else Color(0xFFE5E7EB),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedBhk = bhk },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$bhk",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isSelected) Color.White else AppColors.TextPrimary
                                )
                            }
                        }
                    }
                }

                // Bathrooms
                Column(modifier = Modifier.weight(1f)) {
                    SectionLabel(title = "Bathrooms")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1, 2, 3, 4).forEach { baths ->
                            val isSelected = selectedBathrooms == baths
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) ThemeGreen else Color(0xFFF9FAFB))
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) ThemeGreen else Color(0xFFE5E7EB),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedBathrooms = baths },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$baths",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isSelected) Color.White else AppColors.TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 5. Built-up Area & Property Age
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Built-up Area
                Column(modifier = Modifier.weight(1f)) {
                    SectionLabel(title = "Built-up Area")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = areaSqFtText,
                        onValueChange = { areaSqFtText = it.filter { char -> char.isDigit() } },
                        suffix = {
                            Text(
                                text = "sq ft",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppColors.TextSecondary
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemeGreen,
                            unfocusedBorderColor = Color(0xFFE5E7EB),
                            focusedContainerColor = Color(0xFFF9FAFB),
                            unfocusedContainerColor = Color(0xFFF9FAFB)
                        )
                    )
                }

                // Property Age
                Column(modifier = Modifier.weight(1f)) {
                    SectionLabel(title = "Property Age")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = propertyAgeText,
                        onValueChange = { propertyAgeText = it.filter { char -> char.isDigit() } },
                        suffix = {
                            Text(
                                text = "years",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppColors.TextSecondary
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ThemeGreen,
                            unfocusedBorderColor = Color(0xFFE5E7EB),
                            focusedContainerColor = Color(0xFFF9FAFB),
                            unfocusedContainerColor = Color(0xFFF9FAFB)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 6. Furnishing Status
            SectionLabel(title = "Furnishing Status")
            Spacer(modifier = Modifier.height(8.dp))
            val furnishingOptions = listOf("Unfurnished", "Semi-Furnished", "Fully Furnished")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                furnishingOptions.forEach { opt ->
                    val isSelected = selectedFurnishing.equals(opt, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) ThemeGreen else Color(0xFFF9FAFB))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) ThemeGreen else Color(0xFFE5E7EB),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedFurnishing = opt },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = opt,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else AppColors.TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 7. Parking Availability
            SectionLabel(title = "Parking Availability")
            Spacer(modifier = Modifier.height(8.dp))
            val parkingOptions = listOf("None", "Open", "Covered")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                parkingOptions.forEach { opt ->
                    val isSelected = selectedParking.equals(opt, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) ThemeGreen else Color(0xFFF9FAFB))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) ThemeGreen else Color(0xFFE5E7EB),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedParking = opt },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = opt,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else AppColors.TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 8. Amenities & Features
            SectionLabel(title = "Amenities & Features")
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                availableAmenities.forEach { amenity ->
                    val isSelected = selectedAmenities.contains(amenity)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) ThemeGreen else Color(0xFFF9FAFB))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) ThemeGreen else Color(0xFFE5E7EB),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                if (isSelected) {
                                    selectedAmenities.remove(amenity)
                                } else {
                                    selectedAmenities.add(amenity)
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = amenity,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else AppColors.TextPrimary
                            )
                        }
                    }
                }
            }

            // Local Validation Error Banner (Red)
            if (localValidationError != null) {
                Spacer(modifier = Modifier.height(16.dp))
                PredictionErrorAlert(
                    message = localValidationError ?: "",
                    isAuthError = localValidationError?.contains("401", ignoreCase = true) == true,
                    onLoginClick = { onNavigate?.invoke("login") ?: onBackClick() },
                    onRetryClick = null
                )
            }

            // Backend API Error Card (Red)
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                val isAuth = errorMessage?.contains("401", ignoreCase = true) == true ||
                        errorMessage?.contains("unauthorized", ignoreCase = true) == true ||
                        errorMessage?.contains("log in", ignoreCase = true) == true

                PredictionErrorAlert(
                    message = errorMessage ?: "",
                    isAuthError = isAuth,
                    onLoginClick = { onNavigate?.invoke("login") ?: onBackClick() },
                    onRetryClick = { executePrediction() }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Full-Width Green Button: Predict Monthly Rent with Sparkle Icon
            Button(
                onClick = { executePrediction() },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeGreen,
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF86EFAC),
                    disabledContentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 4.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Calculating AI Estimate...",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "Sparkle Icon",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Predict Monthly Rent",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Results Card (Visible after successful prediction)
            AnimatedVisibility(
                visible = predictionResult != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { 40 }),
                exit = fadeOut()
            ) {
                predictionResult?.let { result ->
                    Column {
                        Spacer(modifier = Modifier.height(28.dp))
                        PredictionResultCard(result = result)
                    }
                }
            }

            // Historical Predictions Section
            if (predictionHistory.isNotEmpty()) {
                Spacer(modifier = Modifier.height(32.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Predictions",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                    Text(
                        text = "${predictionHistory.size} recorded",
                        fontSize = 12.sp,
                        color = AppColors.TextMuted
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    predictionHistory.forEach { item ->
                        PredictionHistoryCard(item = item)
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@Composable
private fun SectionLabel(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = AppColors.TextSecondary
    )
}

@Composable
private fun PredictionResultCard(result: RentalPredictionData) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = ThemeGreenBg,
        border = BorderStroke(1.5.dp, ThemeGreenBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header Row: Badge & Model Version
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ThemeGreen
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "AI Valuation Ready",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Text(
                    text = "Model ${result.modelVersion.ifBlank { "v1.0-rf" }}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Predicted Rent Price
            Text(
                text = "Estimated Monthly Rent",
                fontSize = 13.sp,
                color = AppColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = result.predictedRent,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ThemeGreenDark
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "/ month",
                    fontSize = 14.sp,
                    color = AppColors.TextSecondary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Rent Range & Confidence Metric
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Expected Range",
                            fontSize = 11.sp,
                            color = AppColors.TextSecondary
                        )
                        Text(
                            text = result.estimatedRange,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Model Fit",
                            fontSize = 11.sp,
                            color = AppColors.TextSecondary
                        )
                        Text(
                            text = result.confidence.ifBlank { "High (94%+ fit)" },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ThemeGreenDark
                        )
                    }
                }
            }

            // Key Influencing Factors Explanation
            if (result.explanation.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Key Valuation Factors",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = result.explanation,
                    fontSize = 12.sp,
                    color = AppColors.TextSecondary,
                    lineHeight = 17.sp
                )
            }

            // Disclaimer Note
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFDCFCE7), thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = result.disclaimer.ifBlank {
                    "This is an AI-generated statistical estimate based on recent housing rental market data, not an appraisal or guaranteed price."
                },
                fontSize = 11.sp,
                color = AppColors.TextMuted,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun PredictionErrorAlert(
    message: String,
    isAuthError: Boolean,
    onLoginClick: (() -> Unit)?,
    onRetryClick: (() -> Unit)?
) {
    Surface(
        color = Color(0xFFFEF2F2),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFFFECACA)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = "Error",
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAuthError) "Authentication Required" else "Prediction Error",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF991B1B)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = message,
                        color = Color(0xFF7F1D1D),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }

            if (isAuthError || onRetryClick != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isAuthError && onLoginClick != null) {
                        Button(
                            onClick = onLoginClick,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFDC2626),
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("Log In Again", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (onRetryClick != null) {
                        if (isAuthError) Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onRetryClick,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFDC2626)
                            ),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("Retry", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PredictionHistoryCard(item: PredictionHistoryItemDto) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.summary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextPrimary,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Range: ${item.estimatedRange} · ${item.date}",
                    fontSize = 11.sp,
                    color = AppColors.TextMuted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = item.predictedRent,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = ThemeGreenDark
            )
        }
    }
}



@Composable
private fun RfAiIconButton(modifier: Modifier = Modifier) {
    var showDialog by remember { mutableStateOf(false) }

    // Clickable compact icon button with tree icon and "RF AI" label
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = ThemeGreenBg,
        border = BorderStroke(1.dp, ThemeGreenBorder),
        onClick = { showDialog = true }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AccountTree,
                contentDescription = "AI Model: Random Forest Regression",
                tint = ThemeGreen,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "RF AI",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ThemeGreen,
                maxLines = 1
            )
        }
    }

    // Info popup dialog on tap
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White,
            icon = {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(ThemeGreenBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountTree,
                        contentDescription = null,
                        tint = ThemeGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "AI Model Info",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // AI Model row
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ThemeGreenBg,
                        border = BorderStroke(1.dp, ThemeGreenBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Memory,
                                contentDescription = null,
                                tint = ThemeGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "AI Model: Random Forest Regression",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.TextPrimary
                                )
                            }
                        }
                    }

                    // Purpose row
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF9FAFB),
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = AppColors.TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Purpose: Predicts monthly rental prices using property features.",
                                    fontSize = 12.sp,
                                    color = AppColors.TextPrimary,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = ThemeGreen)
                ) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}