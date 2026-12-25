package com.ugurbuga.nur.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

@Composable
actual fun rememberCompassAzimuth(): State<Float> {
    return remember { mutableFloatStateOf(0f) }
}

@Composable
actual fun rememberUserDistance(): State<String> {
    return remember { mutableStateOf("2.400 km") }
}

@Composable
actual fun rememberQiblaLocationInfo(): State<QiblaLocationInfo?> {
    return remember { mutableStateOf(QiblaLocationInfo()) }
}

@Composable
actual fun rememberLocationPermissionState(): Pair<Boolean, () -> Unit> {
    return Pair(true, {})
}
