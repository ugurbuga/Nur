package com.ugurbuga.nur.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.CLHeading
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberCompassAzimuth(): State<Float> {
    val azimuthState = remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        val manager = CLLocationManager()
        val delegate = object : NSObject(), CLLocationManagerDelegateProtocol {
            override fun locationManager(manager: CLLocationManager, didUpdateHeading: CLHeading) {
                val heading = didUpdateHeading.magneticHeading
                if (heading >= 0) {
                    azimuthState.floatValue = heading.toFloat()
                }
            }
        }
        manager.delegate = delegate
        manager.startUpdatingHeading()

        onDispose {
            manager.stopUpdatingHeading()
            manager.delegate = null
        }
    }

    return azimuthState
}

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberUserDistance(): State<String> {
    val distanceState = remember { mutableStateOf("") }

    DisposableEffect(Unit) {
        val manager = CLLocationManager()
        val delegate = object : NSObject(), CLLocationManagerDelegateProtocol {
            override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
                val location = didUpdateLocations.lastOrNull() as? CLLocation
                if (location != null) {
                    val lat = location.coordinate.useContents { latitude }
                    val lon = location.coordinate.useContents { longitude }
                    val dist = calculateDistanceKm(lat, lon)
                    distanceState.value = "${dist.toInt()} km"
                }
            }
        }
        manager.delegate = delegate
        manager.startUpdatingLocation()

        onDispose {
            manager.stopUpdatingLocation()
            manager.delegate = null
        }
    }

    return distanceState
}

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberQiblaLocationInfo(): State<QiblaLocationInfo?> {
    val infoState = remember { mutableStateOf<QiblaLocationInfo?>(null) }

    DisposableEffect(Unit) {
        val manager = CLLocationManager()
        val delegate = object : NSObject(), CLLocationManagerDelegateProtocol {
            override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
                val location = didUpdateLocations.lastOrNull() as? CLLocation
                if (location != null) {
                    val lat = location.coordinate.useContents { latitude }
                    val lon = location.coordinate.useContents { longitude }
                    val angle = calculateQiblaBearing(lat, lon)
                    val dist = calculateDistanceKm(lat, lon)

                    infoState.value = QiblaLocationInfo(
                        latitude = lat,
                        longitude = lon,
                        qiblaAngle = angle,
                        directionName = "",
                        distanceInt = dist.toInt(),
                        locationName = ""
                    )
                }
            }
        }
        manager.delegate = delegate
        manager.startUpdatingLocation()

        onDispose {
            manager.stopUpdatingLocation()
            manager.delegate = null
        }
    }

    return infoState
}

@Composable
actual fun rememberLocationPermissionState(): Pair<Boolean, () -> Unit> {
    val manager = remember { CLLocationManager() }
    val status = CLLocationManager.authorizationStatus()
    val hasPermission = status == kCLAuthorizationStatusAuthorizedWhenInUse || status == kCLAuthorizationStatusAuthorizedAlways

    val requestPermission = {
        manager.requestWhenInUseAuthorization()
    }

    return Pair(hasPermission, requestPermission)
}

fun calculateQiblaBearing(lat1: Double, lon1: Double, lat2: Double = 21.4225, lon2: Double = 39.8262): Float {
    val phi1 = (lat1 * kotlin.math.PI / 180.0)
    val phi2 = (lat2 * kotlin.math.PI / 180.0)
    val dLambda = ((lon2 - lon1) * kotlin.math.PI / 180.0)

    val y = kotlin.math.sin(dLambda) * kotlin.math.cos(phi2)
    val x = kotlin.math.cos(phi1) * kotlin.math.sin(phi2) - kotlin.math.sin(phi1) * kotlin.math.cos(phi2) * kotlin.math.cos(dLambda)
    var theta = kotlin.math.atan2(y, x)
    theta = theta * 180.0 / kotlin.math.PI
    val bearing = ((theta + 360) % 360).toFloat()
    return ((bearing * 10).toInt()) / 10f
}

fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double = 21.4225, lon2: Double = 39.8262): Double {
    val earthRadiusKm = 6371.0
    val dLat = ((lat2 - lat1) * kotlin.math.PI / 180.0)
    val dLon = ((lon2 - lon1) * kotlin.math.PI / 180.0)
    val a = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
            kotlin.math.cos(lat1 * kotlin.math.PI / 180.0) * kotlin.math.cos(lat2 * kotlin.math.PI / 180.0) *
            kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)
    val c = 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
    return earthRadiusKm * c
}
