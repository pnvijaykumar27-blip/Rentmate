package com.smamove.rentmate.view

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.google.android.gms.location.LocationServices
import com.smamove.rentmate.components.DependentLocationSelector
import com.smamove.rentmate.data.remote.ApiClient
import com.smamove.rentmate.model.Property
import com.smamove.rentmate.repository.LocationRepository
import com.smamove.rentmate.utils.AppColors
import kotlinx.coroutines.delay
import java.util.Locale

data class LocationSuggestion(
    val name: String,
    val city: String = "Chennai",
    val lat: Double = 13.0827,
    val lng: Double = 80.2707
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSearchScreen(
    properties: List<Property>,
    isLoading: Boolean = false,
    onLocationSelected: (location: String, bhk: Int?, propertyType: String?) -> Unit,
    onPropertyClick: (Property) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val popularLocations = remember {
        listOf(
            LocationSuggestion("Chennai", "Tamil Nadu", 13.0827, 80.2707),
            LocationSuggestion("Poonamallee", "Chennai", 13.0473, 80.0945),
            LocationSuggestion("T. Nagar", "Chennai", 13.0418, 80.2341),
            LocationSuggestion("Anna Nagar", "Chennai", 13.0850, 80.2101),
            LocationSuggestion("Avadi", "Chennai", 13.1067, 80.0970),
            LocationSuggestion("Porur", "Chennai", 13.0382, 80.1565),
            LocationSuggestion("Tambaram", "Chennai", 12.9249, 80.1275),
            LocationSuggestion("Velachery", "Chennai", 12.9815, 80.2180),
            LocationSuggestion("Ambattur", "Chennai", 13.1143, 80.1548),
            LocationSuggestion("Guindy", "Chennai", 13.0067, 80.2206)
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    var recentSearches by remember { mutableStateOf(listOf("Poonamallee", "Anna Nagar", "T. Nagar")) }

    var selectedBhk by remember { mutableStateOf<Int?>(null) }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var selectedFurnishing by remember { mutableStateOf<String?>(null) }
    var availableOnly by remember { mutableStateOf(false) }
    var showMapView by remember { mutableStateOf(false) }
    var selectedMapProperty by remember { mutableStateOf<Property?>(null) }
    var detectedGpsLabel by remember { mutableStateOf<String?>(null) }

    var tnState by remember { mutableStateOf("Tamil Nadu") }
    var tnDistrict by remember { mutableStateOf("") }
    var tnCity by remember { mutableStateOf("") }
    var tnLocality by remember { mutableStateOf("") }
    val remoteSuggestions by LocationRepository.suggestions.collectAsState()

    LaunchedEffect(searchQuery) {
        delay(300L)
        debouncedQuery = searchQuery.trim()
        LocationRepository.searchAutocomplete(debouncedQuery, tnState)
    }

    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation() {
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                val label = try {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    @Suppress("DEPRECATION")
                    val list = geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
                    val addr = list?.firstOrNull()
                    addr?.subLocality ?: addr?.locality ?: "Chennai"
                } catch (_: Exception) {
                    "Chennai"
                }
                detectedGpsLabel = "$label (${String.format("%.4f", loc.latitude)}, ${String.format("%.4f", loc.longitude)})"
                searchQuery = label
                if (label !in recentSearches) {
                    recentSearches = (listOf(label) + recentSearches).take(5)
                }
            } else {
                Toast.makeText(context, "Unable to detect GPS location. Ensure GPS is enabled.", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(context, "Location error: ${it.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchCurrentLocation()
        } else {
            Toast.makeText(context, "Location permission denied.", Toast.LENGTH_SHORT).show()
        }
    }

    val suggestions = remember(debouncedQuery, popularLocations) {
        if (debouncedQuery.isBlank()) popularLocations
        else popularLocations.filter {
            it.name.contains(debouncedQuery, ignoreCase = true) ||
                it.city.contains(debouncedQuery, ignoreCase = true)
        }
    }

    val filteredProperties = remember(properties, debouncedQuery, selectedBhk, selectedType, selectedFurnishing, availableOnly) {
        properties.filter { p ->
            val matchLoc = debouncedQuery.isBlank() ||
                debouncedQuery.equals("Chennai", ignoreCase = true) ||
                p.address.contains(debouncedQuery, ignoreCase = true) ||
                p.city.contains(debouncedQuery, ignoreCase = true) ||
                p.name.contains(debouncedQuery, ignoreCase = true)
            val matchBhk = selectedBhk == null || p.bedrooms == selectedBhk
            val matchType = selectedType == null || p.propertyType.equals(selectedType, ignoreCase = true)
            val matchFurn = selectedFurnishing == null || p.furnishing.equals(selectedFurnishing, ignoreCase = true)
            val matchAvail = !availableOnly || p.status.equals("Vacant", ignoreCase = true)
            matchLoc && matchBhk && matchType && matchFurn && matchAvail
        }
    }

    Scaffold(
        containerColor = AppColors.Background,
        topBar = {
            Surface(color = AppColors.Surface, shadowElevation = 2.dp) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AppColors.TextPrimary)
                        }
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Search Chennai, Poonamallee, Anna Nagar...", fontSize = 14.sp) },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = AppColors.PrimaryGreen) },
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
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Use Current Location & Map/List Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                if (fine || coarse) {
                                    fetchCurrentLocation()
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, AppColors.PrimaryGreen)
                        ) {
                            Icon(Icons.Outlined.MyLocation, contentDescription = null, tint = AppColors.PrimaryGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Use Current Location", color = AppColors.PrimaryGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = { showMapView = !showMapView },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryGreen)
                        ) {
                            Icon(if (showMapView) Icons.Outlined.List else Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (showMapView) "List" else "Map", fontSize = 12.sp)
                        }
                    }

                    if (!detectedGpsLabel.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("GPS: $detectedGpsLabel", fontSize = 11.sp, color = AppColors.PrimaryGreen)
                    }
                }
            }
        }
    ) { paddingValues ->
        if (showMapView) {
            // Interactive Map View
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Canvas(modifier = Modifier.fillMaxSize().background(Color(0xFFEFF6F2))) {
                    val step = 60.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        drawLine(Color(0xFFDDEAE2), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(Color(0xFFDDEAE2), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                        y += step
                    }
                }

                // Plot property markers
                filteredProperties.take(10).forEachIndexed { idx, prop ->
                    val xOffset = ((idx % 3) * 105 + 32).dp
                    val yOffset = ((idx / 3) * 110 + 48).dp
                    val isSelected = selectedMapProperty?.id == prop.id
                    Surface(
                        modifier = Modifier
                            .offset(x = xOffset, y = yOffset)
                            .clickable { selectedMapProperty = prop },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) AppColors.PrimaryGreen else AppColors.Surface,
                        border = BorderStroke(1.5.dp, AppColors.PrimaryGreen),
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = prop.rentAmount.substringBefore(" /"),
                            color = if (isSelected) Color.White else AppColors.PrimaryGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                selectedMapProperty?.let { prop ->
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = AppColors.Surface,
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prop.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(prop.address, fontSize = 12.sp, color = AppColors.TextSecondary)
                                Text("${prop.rentAmount} · ${prop.bedrooms} BHK", fontSize = 13.sp, color = AppColors.PrimaryGreen, fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = { onPropertyClick(prop) },
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryGreen),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Details", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Recent Searches
                if (recentSearches.isNotEmpty()) {
                    item {
                        Text("Recent Searches", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppColors.TextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            recentSearches.forEach { recent ->
                                AssistChip(
                                    onClick = { searchQuery = recent },
                                    label = { Text(recent, fontSize = 12.sp) },
                                    leadingIcon = { Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                )
                            }
                        }
                    }
                }

                // Popular / Autocomplete Suggestions
                item {
                    Text(
                        text = if (debouncedQuery.isBlank()) "Popular Locations in Chennai" else "Matching Locations",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        suggestions.forEach { loc ->
                            FilterChip(
                                selected = debouncedQuery.equals(loc.name, ignoreCase = true),
                                onClick = {
                                    searchQuery = loc.name
                                    if (loc.name !in recentSearches) {
                                        recentSearches = (listOf(loc.name) + recentSearches).take(5)
                                    }
                                },
                                label = { Text("${loc.name}, ${loc.city}", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AppColors.PrimaryGreen,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                // Tamil Nadu Dependent Location Dropdowns (State -> District -> City -> Locality)
                item {
                    Text("Browse Tamil Nadu (38 Districts)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppColors.TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    DependentLocationSelector(
                        selectedState = tnState,
                        selectedDistrict = tnDistrict,
                        selectedCity = tnCity,
                        selectedLocality = tnLocality,
                        onStateChange = { tnState = it },
                        onDistrictChange = {
                            tnDistrict = it
                            if (it.isNotBlank()) searchQuery = it
                        },
                        onCityChange = {
                            tnCity = it
                            if (it.isNotBlank()) searchQuery = it
                        },
                        onLocalityChange = {
                            tnLocality = it
                            if (it.isNotBlank()) searchQuery = it
                        }
                    )
                }

                // Filters
                item {
                    Text("Filters", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppColors.TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1, 2, 3).forEach { bhk ->
                            FilterChip(
                                selected = selectedBhk == bhk,
                                onClick = { selectedBhk = if (selectedBhk == bhk) null else bhk },
                                label = { Text("$bhk BHK", fontSize = 12.sp) }
                            )
                        }
                        listOf("Apartment", "House", "Villa", "Studio").forEach { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = if (selectedType == type) null else type },
                                label = { Text(type, fontSize = 12.sp) }
                            )
                        }
                        listOf("Furnished", "Semi-Furnished", "Unfurnished").forEach { furn ->
                            FilterChip(
                                selected = selectedFurnishing == furn,
                                onClick = { selectedFurnishing = if (selectedFurnishing == furn) null else furn },
                                label = { Text(furn, fontSize = 12.sp) }
                            )
                        }
                        FilterChip(
                            selected = availableOnly,
                            onClick = { availableOnly = !availableOnly },
                            label = { Text("Available Only", fontSize = 12.sp) }
                        )
                    }
                }

                // Apply Location to Properties Screen Button
                if (debouncedQuery.isNotBlank()) {
                    item {
                        Button(
                            onClick = { onLocationSelected(debouncedQuery, selectedBhk, selectedType) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryGreen)
                        ) {
                            Text("Apply \"$debouncedQuery\" Filter (${filteredProperties.size} Properties)")
                        }
                    }
                }

                item {
                    Text(
                        text = "Available Apartments (${filteredProperties.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                }

                if (isLoading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AppColors.PrimaryGreen)
                        }
                    }
                } else if (filteredProperties.isEmpty()) {
                    item {
                        Text(
                            text = "No apartments match your selected location and filters.",
                            color = AppColors.TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    items(filteredProperties, key = { it.id }) { prop ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPropertyClick(prop) },
                            shape = RoundedCornerShape(16.dp),
                            color = AppColors.Surface,
                            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                val imgUrl = if (prop.imageUrl.startsWith("http")) prop.imageUrl
                                else ApiClient.getBaseUrl().trimEnd('/') + "/" + prop.imageUrl.trimStart('/')
                                AsyncImage(
                                    model = imgUrl,
                                    contentDescription = prop.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AppColors.Secondary)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prop.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(prop.address, fontSize = 12.sp, color = AppColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${prop.bedrooms} BHK · ${prop.propertyType} · ${prop.furnishing}", fontSize = 11.sp, color = AppColors.TextSecondary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(prop.rentAmount, fontWeight = FontWeight.Bold, color = AppColors.PrimaryGreen, fontSize = 13.sp)
                                        Text(prop.status, fontSize = 11.sp, color = AppColors.PrimaryGreen, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
