package com.ugurbuga.nur.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State

data class QiblaLocationInfo(
    val latitude: Double = 41.0082,
    val longitude: Double = 28.9784,
    val qiblaAngle: Float = 151.6f,
    val directionName: String = "",
    val distanceInt: Int = 2400,
    val locationName: String = ""
)

@Composable
expect fun rememberCompassAzimuth(): State<Float>

@Composable
expect fun rememberUserDistance(): State<String>

@Composable
expect fun rememberQiblaLocationInfo(): State<QiblaLocationInfo?>

@Composable
expect fun rememberLocationPermissionState(): Pair<Boolean, () -> Unit>
