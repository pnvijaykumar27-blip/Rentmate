package com.smamove.rentmate.view

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import com.smamove.rentmate.model.Property
import com.smamove.rentmate.utils.AppColors
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

@Composable
fun PropertyManagementScreen(
    property: Property,
    onBackClick: () -> Unit,
    onSaveChanges: suspend (
        id: Int,
        title: String,
        address: String,
        city: String,
        rentAmount: Double,
        depositAmount: Double,
        bhk: Int,
        bathrooms: Int,
        areaSqFt: Double,
        furnishing: String,
        parking: String,
        description: String,
        status: String,
        landlordName: String,
        landlordPhone: String,
        photoPart: MultipartBody.Part?
    ) -> Result<Boolean>,
    onDeleteProperty: suspend (String) -> Result<Boolean>,
    onDeletedSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember(property.id) { mutableStateOf(property.name) }
    var address by remember(property.id) { mutableStateOf(property.address) }
    var city by remember(property.id) { mutableStateOf(property.city.ifBlank { "Chennai" }) }
    var rentText by remember(property.id) { mutableStateOf(property.rentAmount.filter { it.isDigit() }) }
    var depositText by remember(property.id) { mutableStateOf(if (property.depositAmount > 0) property.depositAmount.toInt().toString() else "0") }
    var bedroomsText by remember(property.id) { mutableStateOf(property.bedrooms.toString()) }
    var bathroomsText by remember(property.id) { mutableStateOf(property.bathrooms.toString()) }
    var areaText by remember(property.id) { mutableStateOf(if (property.areaSqFt > 0) property.areaSqFt.toInt().toString() else "900") }
    var furnishing by remember(property.id) { mutableStateOf(property.furnishing.ifBlank { "Semi-Furnished" }) }
    var parking by remember(property.id) { mutableStateOf(property.parking.ifBlank { "Covered" }) }
    var description by remember(property.id) { mutableStateOf(property.description) }
    var managerName by remember(property.id) { mutableStateOf(property.landlordName) }
    var managerPhone by remember(property.id) { mutableStateOf(property.landlordPhone) }
    var status by remember(property.id) {
        mutableStateOf(if (property.status.equals("Vacant", true)) "Available" else property.status)
    }

    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) selectedPhotoUri = uri
    }

    Scaffold(containerColor = AppColors.Background) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            AppTopHeader(onBackClick = onBackClick)

            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Manage Property",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary
                    )
                    IconButton(onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Check out ${property.name} at ${property.address}, ${property.city} - ${property.rentAmount}\nContact: ${property.landlordName} (${property.landlordPhone})"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Property"))
                    }) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share Property", tint = AppColors.PrimaryGreen)
                    }
                }

                // Property Image Section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = AppColors.Surface,
                    border = BorderStroke(1.dp, Color(0xFFE5E7EB))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Property Image", fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                        val displayModel: Any? = selectedPhotoUri ?: property.imageUrl.takeIf { it.isNotBlank() }?.let {
                            if (it.startsWith("http")) it else ApiClient.getBaseUrl().trimEnd('/') + "/" + it.trimStart('/')
                        }
                        if (displayModel != null) {
                            AsyncImage(
                                model = displayModel,
                                contentDescription = property.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                        OutlinedButton(
                            onClick = { imagePicker.launch("image/*") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (selectedPhotoUri != null) "Change Selected Photo" else "Upload New Photo")
                        }
                    }
                }

                // Property Status
                Text("Property Status", fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Available", "Occupied", "Maintenance", "Unlisted").forEach { st ->
                        FilterChip(
                            selected = status.equals(st, ignoreCase = true),
                            onClick = { status = st },
                            label = { Text(st) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AppColors.PrimaryGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                // Edit Property Details
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Property Name *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City / Location *") }, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = rentText,
                        onValueChange = { rentText = it.filter { c -> c.isDigit() } },
                        label = { Text("Monthly Rent (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = depositText,
                        onValueChange = { depositText = it.filter { c -> c.isDigit() } },
                        label = { Text("Deposit (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = bedroomsText,
                        onValueChange = { bedroomsText = it.filter { c -> c.isDigit() } },
                        label = { Text("Bedrooms") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bathroomsText,
                        onValueChange = { bathroomsText = it.filter { c -> c.isDigit() } },
                        label = { Text("Bathrooms") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = areaText,
                        onValueChange = { areaText = it.filter { c -> c.isDigit() } },
                        label = { Text("Sq.Ft") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = furnishing,
                        onValueChange = { furnishing = it },
                        label = { Text("Furnishing") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = parking,
                        onValueChange = { parking = it },
                        label = { Text("Parking") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                // Landlord / Manager Details
                Text("Landlord / Property Manager", fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                OutlinedTextField(
                    value = managerName,
                    onValueChange = { managerName = it },
                    label = { Text("Manager Name *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = managerPhone,
                    onValueChange = { managerPhone = it },
                    label = { Text("Manager Phone *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!errorMsg.isNullOrBlank()) {
                    Text(errorMsg!!, color = Color(0xFFD32F2F), fontSize = 13.sp)
                }

                Button(
                    enabled = !isSaving,
                    onClick = {
                        val propId = property.id.toIntOrNull()
                        val rentVal = rentText.toDoubleOrNull() ?: 0.0
                        if (propId == null) {
                            errorMsg = "Demo properties cannot be edited in the database."
                            return@Button
                        }
                        if (title.isBlank() || address.isBlank() || rentVal <= 0) {
                            errorMsg = "Please enter valid property name, address, and rent."
                            return@Button
                        }
                        isSaving = true
                        errorMsg = null
                        scope.launch {
                            var photoPart: MultipartBody.Part? = null
                            if (selectedPhotoUri != null) {
                                try {
                                    val tempFile = File(context.cacheDir, "prop_upd_${System.currentTimeMillis()}.jpg")
                                    context.contentResolver.openInputStream(selectedPhotoUri!!)?.use { input ->
                                        FileOutputStream(tempFile).use { output -> input.copyTo(output) }
                                    }
                                    val reqFile = tempFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
                                    photoPart = MultipartBody.Part.createFormData("photo", tempFile.name, reqFile)
                                } catch (_: Exception) { }
                            }

                            val res = onSaveChanges(
                                propId,
                                title,
                                address,
                                city,
                                rentVal,
                                depositText.toDoubleOrNull() ?: 0.0,
                                bedroomsText.toIntOrNull() ?: 2,
                                bathroomsText.toIntOrNull() ?: 2,
                                areaText.toDoubleOrNull() ?: 900.0,
                                furnishing,
                                parking,
                                description,
                                status,
                                managerName,
                                managerPhone,
                                photoPart
                            )
                            isSaving = false
                            res.onSuccess {
                                Toast.makeText(context, "Property updated successfully!", Toast.LENGTH_SHORT).show()
                                onBackClick()
                            }.onFailure { e ->
                                errorMsg = e.message ?: "Failed to update property"
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.PrimaryGreen)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("Save Changes", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }

                OutlinedButton(
                    enabled = !isSaving,
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFD32F2F))
                ) {
                    Icon(Icons.Outlined.Delete, contentDescription = null, tint = Color(0xFFD32F2F))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete Property", color = Color(0xFFD32F2F), fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = AppColors.Surface,
            title = { Text("Delete Property?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete ${property.name}? This action cannot be undone.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    onClick = {
                        showDeleteConfirm = false
                        isSaving = true
                        scope.launch {
                            val res = onDeleteProperty(property.id)
                            isSaving = false
                            res.onSuccess {
                                Toast.makeText(context, "Property deleted.", Toast.LENGTH_SHORT).show()
                                onDeletedSuccess()
                            }.onFailure { e ->
                                errorMsg = e.message ?: "Failed to delete property"
                            }
                        }
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
