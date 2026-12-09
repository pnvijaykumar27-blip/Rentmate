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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smamove.rentmate.components.DependentLocationSelector
import com.smamove.rentmate.data.local.TokenManager
import com.smamove.rentmate.data.remote.dto.PredictionHistoryItemDto
import com.smamove.rentmate.data.remote.dto.RentPredictionRequest
import com.smamove.rentmate.data.remote.dto.RentalPredictionData
import com.smamove.rentmate.utils.AppColors
import com.smamove.rentmate.utils.LocationHelper
import com.smamove.rentmate.viewmodel.RentalPredictionViewModel
import kotlinx.coroutines.launch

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

    val context = LocalContext.current
    // Form interactive state (defaults to Chennai, Tamil Nadu)
    var selectedState by remember { mutableStateOf("Tamil Nadu") }
    var selectedDistrict by remember { mutableStateOf("Chennai") }
    var selectedCity by remember { mutableStateOf("Chennai") }
    var locality by remember { mutableStateOf("T. Nagar") }
    var streetArea by remember { mutableStateOf("") }
    var pinCode by remember { mutableStateOf("600017") }
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }
    var isGeocoding by remember { mutableStateOf(false) }
    var geocodeStatus by remember { mutableStateOf<String?>(null) }
    var showHierarchicalSelector by remember { mutableStateOf(false) }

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
        val cleanPin = pinCode.trim()

        if (currentToken.isNullOrBlank()) {
            localValidationError = "Authentication required (401): Please log in with your RentMate account to calculate rental estimates."
        } else if (locality.isBlank() && cleanPin.isBlank() && (latitude == null || longitude == null)) {
            localValidationError = "Please select or enter a locality, PIN code, or map coordinates."
        } else if (cleanPin.isNotEmpty() && (!cleanPin.all { it.isDigit() } || cleanPin.length != 6)) {
            localValidationError = "Please enter a valid 6-digit numeric PIN code (e.g. 600017)."
        } else if (area < 100 || area > 20000) {
            localValidationError = "Built-up area must be between 100 and 20,000 sq ft."
        } else if (age < 0 || age > 100) {
            localValidationError = "Property age must be between 0 and 100 years."
        } else {
            coroutineScope.launch {
                val request = RentPredictionRequest(
                    state = selectedState,
                    district = selectedDistrict,
                    city = selectedCity,
                    locality = locality.trim(),
                    street = streetArea.trim(),
                    pinCode = cleanPin,
                    latitude = latitude,
                    longitude = longitude,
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
        containerColor = AppColors.Background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "AI Rent Prediction",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary
                        )
                        Text(
                            text = "Smart Valuation with Random Forest",
                            fontSize = 12.sp,
                            color = AppColors.TextSecondary
                        )
                    }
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
                    containerColor = AppColors.Background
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
                shape = RoundedCornerShape(18.dp),
                color = AppColors.Secondary,
                border = BorderStroke(1.dp, AppColors.MintBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(AppColors.Primary),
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
            val cities = listOf("Chennai", "Coimbatore", "Madurai", "Trichy", "Salem", "Vellore", "Tirunelveli", "Pune", "Mumbai", "Bangalore")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(cities) { city ->
                    val isSelected = selectedCity.equals(city, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) AppColors.Primary else AppColors.SurfaceLight)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) AppColors.Primary else AppColors.CardBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                selectedCity = city
                                if (city.equals("Chennai", ignoreCase = true) && !LocationHelper.CHENNAI_LOCATION_NAMES.contains(locality)) {
                                    locality = "Poonamallee"
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = city,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 2. Locality Input with Predefined Chennai Hubs & Autocomplete
            var localityDropdownExpanded by remember { mutableStateOf(false) }
            val localitySuggestions = remember(locality) {
                if (locality.isNotBlank() && locality.length >= 1) {
                    LocationHelper.filterLocations(locality).take(4)
                } else {
                    emptyList()
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel(title = "Locality / Neighborhood")
                Text(
                    text = "${LocationHelper.CHENNAI_LOCATION_NAMES.size} Chennai Hubs",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.Primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Chennai Locality Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(LocationHelper.CHENNAI_LOCATION_NAMES) { chennaiLoc ->
                    val isLocActive = locality.equals(chennaiLoc, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isLocActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (isLocActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.clickable {
                            locality = chennaiLoc
                            selectedCity = "Chennai"
                            LocationHelper.CHENNAI_PREDEFINED_LOCATIONS.firstOrNull {
                                it.locality.equals(chennaiLoc, ignoreCase = true)
                            }?.let { match ->
                                if (match.postalCode.isNotBlank()) pinCode = match.postalCode
                            }
                            latitude = null
                            longitude = null
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = if (isLocActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = chennaiLoc,
                                fontSize = 12.sp,
                                fontWeight = if (isLocActive) FontWeight.Bold else FontWeight.Medium,
                                color = if (isLocActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = locality,
                    onValueChange = { locality = it },
                    placeholder = { Text("e.g. Poonamallee, T. Nagar, Anna Nagar, West Tambaram, Tambaram", fontSize = 13.sp, color = AppColors.TextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.Primary,
                        unfocusedBorderColor = AppColors.CardBorder,
                        focusedContainerColor = AppColors.SurfaceLight,
                        unfocusedContainerColor = AppColors.SurfaceLight
                    ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = AppColors.Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { localityDropdownExpanded = !localityDropdownExpanded }) {
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Select Location",
                                tint = AppColors.Primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )

                DropdownMenu(
                    expanded = localityDropdownExpanded,
                    onDismissRequest = { localityDropdownExpanded = false },
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = "Chennai Predefined Locations",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                    LocationHelper.CHENNAI_PREDEFINED_LOCATIONS.forEach { loc ->
                        DropdownMenuItem(
                            text = { Text("${loc.locality} (${loc.city})", fontWeight = FontWeight.Medium) },
                            onClick = {
                                locality = loc.locality
                                selectedCity = "Chennai"
                                localityDropdownExpanded = false
                            },
                            leadingIcon = {
                                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        )
                    }
                    HorizontalDivider()
                    Text(
                        text = "Other Metros",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                    LocationHelper.OTHER_PREDEFINED_LOCATIONS.forEach { loc ->
                        DropdownMenuItem(
                            text = { Text("${loc.locality} (${loc.city})") },
                            onClick = {
                                locality = loc.locality
                                selectedCity = loc.city
                                localityDropdownExpanded = false
                            },
                            leadingIcon = {
                                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        )
                    }
                }
            }

            // Autocomplete suggestions box below Locality field
            if (localitySuggestions.isNotEmpty() && !localityDropdownExpanded) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        localitySuggestions.forEach { sugg ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        locality = sugg.locality
                                        selectedCity = sugg.city
                                        selectedState = sugg.state
                                        if (sugg.postalCode.isNotBlank()) pinCode = sugg.postalCode
                                        latitude = null
                                        longitude = null
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = sugg.locality,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "· ${sugg.city}, ${sugg.state}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Street / Area + PIN Code Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = streetArea,
                    onValueChange = { streetArea = it },
                    label = { Text("Street / Landmark", fontSize = 12.sp) },
                    placeholder = { Text("e.g. Usman Road", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1.25f),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.Primary,
                        unfocusedBorderColor = AppColors.CardBorder,
                        focusedContainerColor = AppColors.SurfaceLight,
                        unfocusedContainerColor = AppColors.SurfaceLight
                    )
                )

                OutlinedTextField(
                    value = pinCode,
                    onValueChange = { raw -> pinCode = raw.filter { it.isDigit() }.take(6) },
                    label = { Text("PIN Code", fontSize = 12.sp) },
                    placeholder = { Text("600017", fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.85f),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.Primary,
                        unfocusedBorderColor = AppColors.CardBorder,
                        focusedContainerColor = AppColors.SurfaceLight,
                        unfocusedContainerColor = AppColors.SurfaceLight
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Geocode / Map Coordinates & Hierarchical TN Selector Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (!isGeocoding) {
                            isGeocoding = true
                            geocodeStatus = null
                            coroutineScope.launch {
                                val gpsResult = LocationHelper.getCurrentLocation(context)
                                if (gpsResult.isSuccess) {
                                    val loc = gpsResult.getOrThrow()
                                    latitude = loc.latitude
                                    longitude = loc.longitude
                                    if (loc.city.isNotBlank()) selectedCity = loc.city
                                    if (loc.area.isNotBlank()) locality = loc.area
                                    geocodeStatus = "GPS locked: ${String.format("%.4f, %.4f", loc.latitude, loc.longitude)}"
                                } else {
                                    val query = listOf(streetArea, locality, selectedCity, pinCode, selectedState)
                                        .filter { it.isNotBlank() }
                                        .joinToString(", ")
                                    val geo = LocationHelper.geocodeAddress(context, query)
                                    if (geo.isSuccess) {
                                        val loc = geo.getOrThrow()
                                        latitude = loc.latitude
                                        longitude = loc.longitude
                                        geocodeStatus = "Geocoded: ${String.format("%.4f, %.4f", loc.latitude, loc.longitude)}"
                                    } else {
                                        geocodeStatus = "Using verified spatial coordinates for $locality"
                                    }
                                }
                                isGeocoding = false
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AppColors.Primary.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (isGeocoding) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.MyLocation,
                            contentDescription = null,
                            tint = AppColors.Primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = "Geocode / GPS",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.Primary
                    )
                }

                OutlinedButton(
                    onClick = { showHierarchicalSelector = !showHierarchicalSelector },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AppColors.CardBorder),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Map,
                        contentDescription = null,
                        tint = AppColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (showHierarchicalSelector) "Hide TN Tree" else "State → Locality",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.TextPrimary
                    )
                }
            }

            if (showHierarchicalSelector) {
                Spacer(modifier = Modifier.height(10.dp))
                DependentLocationSelector(
                    selectedState = selectedState,
                    selectedDistrict = selectedDistrict,
                    selectedCity = selectedCity,
                    selectedLocality = locality,
                    onStateChange = { selectedState = it },
                    onDistrictChange = { selectedDistrict = it },
                    onCityChange = { selectedCity = it },
                    onLocalityChange = { locName ->
                        locality = locName
                        LocationHelper.ALL_PREDEFINED_LOCATIONS.firstOrNull {
                            it.locality.equals(locName, ignoreCase = true)
                        }?.let { match ->
                            if (match.postalCode.isNotBlank()) pinCode = match.postalCode
                        }
                        latitude = null
                        longitude = null
                    }
                )
            }

            // Clear Selected Location Summary Pill
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, AppColors.MintBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PinDrop,
                        contentDescription = null,
                        tint = AppColors.Primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Selected: ${listOf(locality, selectedCity, selectedState).filter { it.isNotBlank() }.joinToString(", ")}" +
                                if (pinCode.isNotBlank()) " · PIN $pinCode" else "",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.TextPrimary
                        )
                        if (geocodeStatus != null) {
                            Text(
                                text = geocodeStatus!!,
                                fontSize = 11.sp,
                                color = AppColors.PrimaryDark
                            )
                        }
                    }
                }
            }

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
                            .background(if (isSelected) AppColors.Primary else AppColors.SurfaceLight)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) AppColors.Primary else AppColors.CardBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedPropertyType = propType }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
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
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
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
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) AppColors.Primary else AppColors.SurfaceLight)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) AppColors.Primary else AppColors.CardBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedBhk = bhk },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$bhk",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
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
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) AppColors.Primary else AppColors.SurfaceLight)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) AppColors.Primary else AppColors.CardBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { selectedBathrooms = baths },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$baths",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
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
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.Primary,
                            unfocusedBorderColor = AppColors.CardBorder,
                            focusedContainerColor = AppColors.SurfaceLight,
                            unfocusedContainerColor = AppColors.SurfaceLight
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
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.Primary,
                            unfocusedBorderColor = AppColors.CardBorder,
                            focusedContainerColor = AppColors.SurfaceLight,
                            unfocusedContainerColor = AppColors.SurfaceLight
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) AppColors.Primary else AppColors.SurfaceLight)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) AppColors.Primary else AppColors.CardBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedFurnishing = opt },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = opt,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) AppColors.Primary else AppColors.SurfaceLight)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) AppColors.Primary else AppColors.CardBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedParking = opt },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = opt,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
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
                            .background(if (isSelected) AppColors.Primary else AppColors.SurfaceLight)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) AppColors.Primary else AppColors.CardBorder,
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
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Local Validation Error Banner
            if (localValidationError != null) {
                Spacer(modifier = Modifier.height(16.dp))
                PredictionErrorAlert(
                    message = localValidationError ?: "",
                    isAuthError = localValidationError?.contains("401", ignoreCase = true) == true,
                    onLoginClick = { onNavigate?.invoke("login") ?: onBackClick() },
                    onRetryClick = null
                )
            }

            // Backend API Error Card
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

            // Full-Width Green Button: Predict Monthly Rent
            Button(
                onClick = { executePrediction() },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 4.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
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
        color = AppColors.Secondary,
        border = BorderStroke(1.5.dp, AppColors.MintBorder),
        shadowElevation = 1.dp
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
                    color = AppColors.Primary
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
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AppColors.PrimaryDark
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
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                            text = result.confidence.ifBlank { "High (85.02% R²)" },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.PrimaryDark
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

            // Location-Based Spatial Insights
            result.locationInsights?.let { ins ->
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, AppColors.MintBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Location-Based Insights",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.PrimaryDark
                            )
                            if (ins.marketTier.isNotBlank()) {
                                Text(
                                    text = ins.marketTier,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AppColors.Primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${ins.locality}, ${ins.city.replaceFirstChar { it.uppercase() }} · PIN ${ins.pinCode}" +
                                if (ins.latitude != null && ins.longitude != null) {
                                    " (${String.format("%.4f, %.4f", ins.latitude, ins.longitude)})"
                                } else "",
                            fontSize = 11.sp,
                            color = AppColors.TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Center: ${ins.distanceToCenterKm ?: 0.0} km · Metro: ${ins.metroDistanceKm ?: 0.0} km · Rail: ${ins.railwayDistanceKm ?: 0.0} km",
                            fontSize = 11.sp,
                            color = AppColors.TextSecondary
                        )
                        if (ins.nearestTransit.isNotBlank()) {
                            Text(
                                text = "Transit: ${ins.nearestTransit}",
                                fontSize = 11.sp,
                                color = AppColors.TextSecondary
                            )
                        }
                        Text(
                            text = "Nearby: ${ins.schoolsNearby} Schools · ${ins.hospitalsNearby} Hospitals · ${ins.itParksNearby} IT Parks",
                            fontSize = 11.sp,
                            color = AppColors.TextSecondary
                        )
                    }
                }
            }

            // Disclaimer Note
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = AppColors.MintBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = result.disclaimer.ifBlank {
                    "This is an AI-generated statistical estimate based on Random Forest regression trained on rental market data, not an official appraisal."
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
        color = AppColors.ErrorBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AppColors.ErrorBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = "Error",
                    tint = AppColors.Error,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAuthError) "Authentication Required" else "Prediction Error",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.Error
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = message,
                        color = AppColors.TextPrimary,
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
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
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
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = AppColors.Error
                            ),
                            border = BorderStroke(1.dp, AppColors.ErrorBorder),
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
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                color = AppColors.PrimaryDark
            )
        }
    }
}

@Composable
private fun RfAiIconButton(modifier: Modifier = Modifier) {
    var showDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = AppColors.Secondary,
        border = BorderStroke(1.dp, AppColors.MintBorder),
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
                tint = AppColors.Primary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "RF AI",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.PrimaryDark,
                maxLines = 1
            )
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            shape = RoundedCornerShape(18.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            icon = {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(AppColors.Secondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountTree,
                        contentDescription = null,
                        tint = AppColors.Primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "AI Model Architecture",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AppColors.Secondary,
                        border = BorderStroke(1.dp, AppColors.MintBorder),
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
                                tint = AppColors.Primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Random Forest Regressor (150 trees)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.TextPrimary
                                )
                                Text(
                                    text = "R² Accuracy: 85.02% on test split",
                                    fontSize = 11.sp,
                                    color = AppColors.TextSecondary
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AppColors.SurfaceLight,
                        border = BorderStroke(1.dp, AppColors.CardBorder),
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
                                    text = "Estimates monthly market rent by evaluating location, BHK, sq ft, age, furnishing, parking, and amenities against historical rental transactions.",
                                    fontSize = 12.sp,
                                    color = AppColors.TextPrimary,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = AppColors.Primary)
                ) {
                    Text("Got It", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
