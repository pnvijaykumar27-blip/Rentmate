package com.smamove.rentmate.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.smamove.rentmate.repository.LocationRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DependentLocationSelector(
    selectedState: String,
    selectedDistrict: String,
    selectedCity: String,
    selectedLocality: String,
    onStateChange: (String) -> Unit,
    onDistrictChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onLocalityChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val states by LocationRepository.states.collectAsState()
    val districts by LocationRepository.districts.collectAsState()
    val cities by LocationRepository.cities.collectAsState()
    val localities by LocationRepository.localities.collectAsState()

    LaunchedEffect(selectedState) {
        LocationRepository.loadDistricts(selectedState.ifBlank { "Tamil Nadu" })
    }
    LaunchedEffect(selectedDistrict) {
        if (selectedDistrict.isNotBlank()) {
            LocationRepository.loadCities(selectedDistrict, selectedState.ifBlank { "Tamil Nadu" })
        }
    }
    LaunchedEffect(selectedCity, selectedDistrict) {
        if (selectedCity.isNotBlank()) {
            LocationRepository.loadLocalities(selectedCity, selectedDistrict, selectedState.ifBlank { "Tamil Nadu" })
        }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            SimpleDropdownField(
                label = "State",
                selected = selectedState.ifBlank { "Tamil Nadu" },
                options = states.ifEmpty { listOf("Tamil Nadu") },
                onSelect = {
                    onStateChange(it)
                    onDistrictChange("")
                    onCityChange("")
                    onLocalityChange("")
                },
                modifier = Modifier.weight(1f)
            )
            SimpleDropdownField(
                label = "District",
                selected = selectedDistrict.ifBlank { "Select District" },
                options = districts,
                onSelect = {
                    onDistrictChange(it)
                    onCityChange("")
                    onLocalityChange("")
                },
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            SimpleDropdownField(
                label = "City / Town",
                selected = selectedCity.ifBlank { "Select City" },
                options = cities,
                onSelect = {
                    onCityChange(it)
                    onLocalityChange("")
                },
                modifier = Modifier.weight(1f)
            )
            SimpleDropdownField(
                label = "Locality",
                selected = selectedLocality.ifBlank { "Select Locality" },
                options = localities,
                onSelect = { onLocalityChange(it) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleDropdownField(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (options.isNotEmpty()) expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt) },
                    onClick = {
                        onSelect(opt)
                        expanded = false
                    }
                )
            }
        }
    }
}
