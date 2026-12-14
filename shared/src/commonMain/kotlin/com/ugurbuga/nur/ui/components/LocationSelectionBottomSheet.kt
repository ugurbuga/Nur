package com.ugurbuga.nur.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ugurbuga.nur.data.model.City
import com.ugurbuga.nur.data.model.Country
import com.ugurbuga.nur.data.model.District
import com.ugurbuga.nur.ui.theme.NurTheme
import com.ugurbuga.nur.ui.viewmodel.LocationSelectionUiState
import com.ugurbuga.nur.ui.viewmodel.LocationSelectionViewModel
import nur.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun LocationSelectionBottomSheet(
    viewModel: LocationSelectionViewModel = viewModel { LocationSelectionViewModel() },
    onDismiss: () -> Unit,
    onLocationSelected: (districtId: String, locationName: String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.resetToInitialStep()
    }

    LocationSelectionBottomSheetContent(
        uiState = uiState,
        onSearchQueryChange = { viewModel.setSearchQuery(it) },
        onCountrySelect = { viewModel.selectCountry(it) },
        onCitySelect = { viewModel.selectCity(it) },
        onDistrictSelect = { districtId, locationName ->
            onLocationSelected(districtId, locationName)
            onDismiss()
        },
        onBackStep = { viewModel.goToStep(uiState.step - 1) },
        onDismiss = onDismiss
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSelectionBottomSheetContent(
    uiState: LocationSelectionUiState,
    onSearchQueryChange: (String) -> Unit,
    onCountrySelect: (Country) -> Unit,
    onCitySelect: (City) -> Unit,
    onDistrictSelect: (String, String) -> Unit,
    onBackStep: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row: Title & Back Navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState.step > 1) {
                        IconButton(onClick = onBackStep) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.back),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = when (uiState.step) {
                            1 -> stringResource(Res.string.select_country)
                            2 -> stringResource(Res.string.select_city_suffix, uiState.selectedCountry?.UlkeAdi ?: "")
                            3 -> stringResource(Res.string.select_district_suffix, uiState.selectedCity?.SehirAdi ?: "")
                            else -> stringResource(Res.string.select_location)
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Search Bar Input
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = when (uiState.step) {
                            1 -> stringResource(Res.string.search_country)
                            2 -> stringResource(Res.string.search_city)
                            else -> stringResource(Res.string.search_district)
                        }
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(Res.string.clear))
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            )

            // Content List
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    when (uiState.step) {
                        1 -> {
                            items(uiState.filteredCountries) { country ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .noRippleClickable { onCountrySelect(country) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = country.UlkeAdi,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        }
                        2 -> {
                            items(uiState.filteredCities) { city ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .noRippleClickable { onCitySelect(city) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = city.SehirAdi,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        }
                        3 -> {
                            items(uiState.filteredDistricts) { district ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .noRippleClickable {
                                            val cityName = uiState.selectedCity?.SehirAdi ?: ""
                                            val locationName = "$cityName, ${district.IlceAdi}"
                                            onDistrictSelect(district.IlceID, locationName)
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Text(
                                        text = district.IlceAdi,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Location Selection BottomSheet Light")
@Composable
fun LocationSelectionBottomSheetLightPreview() {
    val sampleState = LocationSelectionUiState(
        step = 1,
        countries = listOf(
            Country("TÜRKİYE", "TURKEY", "2"),
            Country("ALMANYA", "GERMANY", "13")
        )
    )
    NurTheme(darkTheme = false) {
        LocationSelectionBottomSheetContent(
            uiState = sampleState,
            onSearchQueryChange = {},
            onCountrySelect = {},
            onCitySelect = {},
            onDistrictSelect = { _, _ -> },
            onBackStep = {},
            onDismiss = {}
        )
    }
}

@Preview(name = "Location Selection BottomSheet Dark")
@Composable
fun LocationSelectionBottomSheetDarkPreview() {
    val sampleState = LocationSelectionUiState(
        step = 1,
        countries = listOf(
            Country("TÜRKİYE", "TURKEY", "2")
        )
    )
    NurTheme(darkTheme = true) {
        LocationSelectionBottomSheetContent(
            uiState = sampleState,
            onSearchQueryChange = {},
            onCountrySelect = {},
            onCitySelect = {},
            onDistrictSelect = { _, _ -> },
            onBackStep = {},
            onDismiss = {}
        )
    }
}
