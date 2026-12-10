package com.ugurbuga.nur.ui.screens.settings

import androidx.compose.runtime.Composable
import com.ugurbuga.inspecto.Inspecto
import com.ugurbuga.nur.ui.screens.SettingsScreen
import com.ugurbuga.nur.ui.screens.ThemeOption
import com.ugurbuga.previo.runtime.Previo

@Composable
fun SettingsRoute(
    locationName: String = "",
    selectedTheme: ThemeOption,
    onThemeSelect: (ThemeOption) -> Unit,
    onLocationSelected: (districtId: String, name: String) -> Unit = { _, _ -> },
    onBack: () -> Unit = {}
) {
    SettingsScreen(
        locationName = locationName,
        selectedTheme = selectedTheme,
        onThemeSelect = onThemeSelect,
        onLocationSelected = onLocationSelected,
        onResetDefaults = {},
        onOpenInspecto = { Inspecto.launch() },
        onOpenPrevio = { Previo.launch() },
        onBack = onBack
    )
}
