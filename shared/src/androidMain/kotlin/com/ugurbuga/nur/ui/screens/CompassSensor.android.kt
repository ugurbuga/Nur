package com.ugurbuga.nur.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

@Composable
actual fun rememberCompassAzimuth(): State<Float> {
    val context = LocalContext.current
    val azimuthState = remember { mutableFloatStateOf(0f) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetometer = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        var gravity = floatArrayOf(0f, 0f, 0f)
        var geomagnetic = floatArrayOf(0f, 0f, 0f)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    gravity = event.values.clone()
                } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    geomagnetic = event.values.clone()
                }
                val r = FloatArray(9)
                val i = FloatArray(9)
                if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                    val orientation = FloatArray(3)
                    SensorManager.getOrientation(r, orientation)
                    val azimuthRad = orientation[0]
                    var azimuthDeg = Math.toDegrees(azimuthRad.toDouble()).toFloat()
                    azimuthDeg = (azimuthDeg + 360) % 360
                    azimuthState.floatValue = azimuthDeg
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager?.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        sensorManager?.registerListener(listener, magnetometer, SensorManager.SENSOR_DELAY_UI)

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    return azimuthState
}

@Composable
actual fun rememberUserDistance(): State<String> {
    val context = LocalContext.current
    val distanceState = remember { mutableStateOf("") }

    DisposableEffect(context) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        try {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                val location = locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                if (location != null) {
                    val dist = calculateDistanceKm(location.latitude, location.longitude)
                    distanceState.value = "${dist.toInt()} km"
                }
            }
        } catch (_: Exception) {}
        onDispose {}
    }

    return distanceState
}

@SuppressLint("MissingPermission")
@Composable
actual fun rememberQiblaLocationInfo(): State<QiblaLocationInfo?> {
    val context = LocalContext.current
    val infoState = remember { mutableStateOf<QiblaLocationInfo?>(null) }

    val hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    DisposableEffect(context, hasPermission) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

        val updateLocation = { location: android.location.Location? ->
            if (location != null) {
                val lat = location.latitude
                val lon = location.longitude
                val angle = calculateQiblaBearing(lat, lon)
                val dist = calculateDistanceKm(lat, lon)

                val geocoder = android.location.Geocoder(context, java.util.Locale("tr", "TR"))
                val locationNameStr = try {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(lat, lon, 1)
                    val address = addresses?.firstOrNull()
                    val city = address?.locality ?: address?.subAdminArea ?: address?.adminArea ?: ""
                    val country = address?.countryName ?: ""
                    if (city.isNotBlank() && country.isNotBlank()) "$city, $country" else city
                } catch (_: Exception) {
                    ""
                }

                infoState.value = QiblaLocationInfo(
                    latitude = lat,
                    longitude = lon,
                    qiblaAngle = angle,
                    directionName = "",
                    distanceInt = dist.toInt(),
                    locationName = locationNameStr
                )
            }
        }

        var locationListener: android.location.LocationListener? = null

        try {
            if (hasPermission && locationManager != null) {
                val lastKnown = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                updateLocation(lastKnown)

                locationListener = object : android.location.LocationListener {
                    override fun onLocationChanged(location: android.location.Location) {
                        updateLocation(location)
                    }
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }

                try {
                    locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        2000L,
                        5f,
                        locationListener
                    )
                    locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        2000L,
                        5f,
                        locationListener
                    )
                } catch (_: SecurityException) {}
            }
        } catch (_: Exception) {}

        onDispose {
            try {
                if (locationListener != null && locationManager != null) {
                    locationManager.removeUpdates(locationListener)
                }
            } catch (_: Exception) {}
        }
    }

    return infoState
}

@Composable
actual fun rememberLocationPermissionState(): Pair<Boolean, () -> Unit> {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    val requestPermission = {
        launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    return Pair(hasPermission, requestPermission)
}

fun calculateQiblaBearing(lat1: Double, lon1: Double, lat2: Double = 21.4225, lon2: Double = 39.8262): Float {
    val phi1 = Math.toRadians(lat1)
    val phi2 = Math.toRadians(lat2)
    val dLambda = Math.toRadians(lon2 - lon1)

    val y = Math.sin(dLambda) * Math.cos(phi2)
    val x = Math.cos(phi1) * Math.sin(phi2) - Math.sin(phi1) * Math.cos(phi2) * Math.cos(dLambda)
    var theta = Math.atan2(y, x)
    theta = Math.toDegrees(theta)
    val bearing = ((theta + 360) % 360).toFloat()
    return ((bearing * 10).toInt()) / 10f
}

fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double = 21.4225, lon2: Double = 39.8262): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
            kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
            kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)
    val c = 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
    return earthRadiusKm * c
}
