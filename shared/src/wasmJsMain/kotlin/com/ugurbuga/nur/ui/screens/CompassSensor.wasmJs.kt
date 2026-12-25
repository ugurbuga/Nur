package com.ugurbuga.nur.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalWasmJsInterop::class)
@Suppress("UNUSED_PARAMETER")
private fun startJsOrientationListener(onHeadingChanged: (Float) -> Unit): JsAny = js("""
    (() => {
        const listener = (event) => {
            let heading = null;
            if (event.webkitCompassHeading !== undefined && event.webkitCompassHeading !== null) {
                heading = event.webkitCompassHeading;
            } else if (event.alpha !== undefined && event.alpha !== null) {
                heading = (360 - event.alpha) % 360;
            }
            if (heading !== null && !isNaN(heading)) {
                onHeadingChanged(heading);
            }
        };
        if ('DeviceOrientationEvent' in window) {
            window.addEventListener('deviceorientationabsolute', listener, true);
            window.addEventListener('deviceorientation', listener, true);
        }
        return listener;
    })()
""")

@OptIn(ExperimentalWasmJsInterop::class)
@Suppress("UNUSED_PARAMETER")
private fun stopJsOrientationListener(listener: JsAny): Unit = js("""
    (() => {
        if ('DeviceOrientationEvent' in window) {
            window.removeEventListener('deviceorientationabsolute', listener, true);
            window.removeEventListener('deviceorientation', listener, true);
        }
    })()
""")

@OptIn(ExperimentalWasmJsInterop::class)
@Suppress("UNUSED_PARAMETER")
private fun startJsGeolocation(onLocationUpdated: (Double, Double) -> Unit): Unit = js("""
    (() => {
        if ('geolocation' in navigator) {
            navigator.geolocation.watchPosition(
                (pos) => {
                    onLocationUpdated(pos.coords.latitude, pos.coords.longitude);
                },
                (err) => console.error(err),
                { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
            );
        }
    })()
""")

@OptIn(ExperimentalWasmJsInterop::class)
@Composable
actual fun rememberCompassAzimuth(): State<Float> {
    val azimuthState = remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        val listener = startJsOrientationListener { heading ->
            azimuthState.floatValue = heading
        }
        onDispose {
            stopJsOrientationListener(listener)
        }
    }

    return azimuthState
}

private fun calculateQiblaAngle(lat: Double, lon: Double): Float {
    val kaabaLat = 21.4225
    val kaabaLon = 39.8262

    val phi1 = lat * kotlin.math.PI / 180.0
    val phi2 = kaabaLat * kotlin.math.PI / 180.0
    val deltaLambda = (kaabaLon - lon) * kotlin.math.PI / 180.0

    val y = sin(deltaLambda) * cos(phi2)
    val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)

    val bearingRad = atan2(y, x)
    val bearingDeg = (bearingRad * 180.0 / kotlin.math.PI + 360.0) % 360.0
    return bearingDeg.toFloat()
}

private fun calculateDistanceKm(lat: Double, lon: Double): Int {
    val kaabaLat = 21.4225
    val kaabaLon = 39.8262

    val r = 6371.0
    val dLat = (kaabaLat - lat) * kotlin.math.PI / 180.0
    val dLon = (kaabaLon - lon) * kotlin.math.PI / 180.0

    val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
            cos(lat * kotlin.math.PI / 180.0) * cos(kaabaLat * kotlin.math.PI / 180.0) *
            sin(dLon / 2.0) * sin(dLon / 2.0)
    val c = 2.0 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1.0 - a))
    return (r * c).roundToInt()
}

@OptIn(ExperimentalWasmJsInterop::class)
@Composable
actual fun rememberQiblaLocationInfo(): State<QiblaLocationInfo?> {
    val locationInfoState = remember { mutableStateOf<QiblaLocationInfo?>(QiblaLocationInfo()) }

    DisposableEffect(Unit) {
        startJsGeolocation { lat, lon ->
            val angle = calculateQiblaAngle(lat, lon)
            val dist = calculateDistanceKm(lat, lon)
            locationInfoState.value = QiblaLocationInfo(
                latitude = lat,
                longitude = lon,
                qiblaAngle = angle,
                distanceInt = dist,
                directionName = "Güneydoğu"
            )
        }
        onDispose {}
    }

    return locationInfoState
}

@Composable
actual fun rememberUserDistance(): State<String> {
    val info = rememberQiblaLocationInfo().value
    val distStr = remember(info) {
        val distKm = info?.distanceInt ?: 2400
        val formatted = if (distKm >= 1000) {
            val thousands = distKm / 1000
            val remainder = distKm % 1000
            val remStr = remainder.toString().padStart(3, '0')
            "$thousands.$remStr km"
        } else {
            "$distKm km"
        }
        formatted
    }
    return remember(distStr) { mutableStateOf(distStr) }
}

@Composable
actual fun rememberLocationPermissionState(): Pair<Boolean, () -> Unit> {
    return Pair(true, {})
}
