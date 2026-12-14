package com.ugurbuga.nur.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ugurbuga.nur.ui.components.noRippleClickable
import com.ugurbuga.nur.ui.theme.NurTheme
import com.ugurbuga.nur.ui.theme.getCormorantFontFamily
import nur.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

enum class QiblaScreenState {
    INITIAL_LOADING,
    PERMISSION_REQUIRED,
    COMPASS
}

@Composable
fun QiblaScreen() {
    val azimuth by rememberCompassAzimuth()
    val qiblaInfo by rememberQiblaLocationInfo()
    val (hasLocationPermission, requestPermission) = rememberLocationPermissionState()

    var screenState by remember { mutableStateOf(QiblaScreenState.INITIAL_LOADING) }

    LaunchedEffect(hasLocationPermission) {
        screenState = if (hasLocationPermission) {
            QiblaScreenState.COMPASS
        } else {
            QiblaScreenState.PERMISSION_REQUIRED
        }
    }

    QiblaContent(
        azimuth = azimuth,
        qiblaInfo = qiblaInfo,
        screenState = screenState,
        hasLocationPermission = hasLocationPermission,
        onRequestPermission = requestPermission
    )
}

@Composable
fun getDirectionNameRes(angle: Float): String {
    val res = when {
        angle in 0f..22.5f || angle > 337.5f -> Res.string.direction_north
        angle in 22.5f..67.5f -> Res.string.direction_northeast
        angle in 67.5f..112.5f -> Res.string.direction_east
        angle in 112.5f..157.5f -> Res.string.direction_southeast
        angle in 157.5f..202.5f -> Res.string.direction_south
        angle in 202.5f..247.5f -> Res.string.direction_southwest
        angle in 247.5f..292.5f -> Res.string.direction_west
        else -> Res.string.direction_northwest
    }
    return stringResource(res)
}

fun formatCoordinate(value: Double): String {
    val intPart = value.toInt()
    val fracPart = kotlin.math.abs(((value - intPart) * 10000).toInt())
    val fracStr = if (fracPart < 10) "000$fracPart" else if (fracPart < 100) "00$fracPart" else if (fracPart < 1000) "0$fracPart" else "$fracPart"
    return "$intPart.$fracStr"
}

@Composable
fun QiblaContent(
    azimuth: Float,
    qiblaInfo: QiblaLocationInfo?,
    screenState: QiblaScreenState,
    hasLocationPermission: Boolean,
    onRequestPermission: () -> Unit
) {
    val cormorantFont = getCormorantFontFamily()
    val scrollState = rememberScrollState()

    val info = qiblaInfo
    val directionName = if (info != null) getDirectionNameRes(info.qiblaAngle) else ""
    val distanceText = if (info != null) stringResource(Res.string.distance_format, info.distanceInt.toString()) else ""
    val coordsText = if (info != null) {
        stringResource(Res.string.coordinates_format, formatCoordinate(info.latitude), formatCoordinate(info.longitude))
    } else ""

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header: "Kıble" title + Compass Icon Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.qibla),
                    fontFamily = cormorantFont,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 32.sp
                )

                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .size(40.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            when (screenState) {
                QiblaScreenState.INITIAL_LOADING -> {
                    // State 1: Clean Initial Loading (No permission card flicker on launch!)
                }

                QiblaScreenState.PERMISSION_REQUIRED -> {
                    // State 2: Permission Required Card
                    Spacer(modifier = Modifier.height(40.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = stringResource(Res.string.permission_denied_message),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = stringResource(Res.string.permission_rationale),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onRequestPermission,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text(
                                    text = stringResource(Res.string.grant_permission),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }

                QiblaScreenState.COMPASS -> {
                    // State 3: Interactive Compass View
                    if (info != null) {
                        // Location Bar matching Mockup 4
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .noRippleClickable {
                                    if (!hasLocationPermission) {
                                        onRequestPermission()
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = info.locationName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = coordsText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Hero Compass Card
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = stringResource(Res.string.qibla_direction),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "${info.qiblaAngle}°".replace('.', ','),
                                        fontFamily = cormorantFont,
                                        style = MaterialTheme.typography.displayLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 44.sp
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = directionName,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                // Refined Compass Dial with dynamic Qibla sector arc and dual-tone pointer
                                CompassDialView(azimuth = azimuth, qiblaAngle = info.qiblaAngle)
                            }
                        }

                        // Side-by-Side Target & Distance Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = stringResource(Res.string.target_label),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = stringResource(Res.string.target_kaaba),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = stringResource(Res.string.estimated_distance),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = distanceText,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Measurement Tip Banner matching Mockup 4
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = stringResource(Res.string.measurement_tip_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(Res.string.measurement_tip_body),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        // Location fetching in progress
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CompassDialView(azimuth: Float, qiblaAngle: Float) {
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val dialBg = if (isDark) Color(0xFF13201B) else Color(0xFFEAF2EE)
    val dialBorder = if (isDark) Color(0xFF1B382F) else Color(0xFFD0DCD6)
    val tickColor = if (isDark) Color(0xFF75AD92) else Color(0xFF267A62)
    val cardinalColor = if (isDark) Color(0xFFD9B77A) else Color(0xFF8C6D33)
    val arrowFrontColor = if (isDark) Color(0xFFA5EDC9) else Color(0xFF267A62)
    val arrowBackColor = if (isDark) Color(0xFF2B4D43) else Color(0xFF8FAEA2)

    Box(
        modifier = Modifier
            .size(260.dp)
            .clip(CircleShape)
            .background(dialBg)
            .border(
                width = 2.dp,
                color = dialBorder,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        // Rotating compass dial container (-azimuth)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .rotate(-azimuth),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = center
                val radius = size.minDimension / 2f - 12.dp.toPx()
                val innerRadius1 = radius * 0.75f
                val innerRadius2 = radius * 0.5f

                // 1. Draw outer tick marks (72 ticks: every 5 degrees)
                for (i in 0 until 72) {
                    val angle = i * 6.0 * (kotlin.math.PI / 180.0)
                    val isMajor = i % 15 == 0
                    val isMedium = i % 5 == 0
                    val tickLength = if (isMajor) 14.dp.toPx() else if (isMedium) 10.dp.toPx() else 6.dp.toPx()
                    val strokeW = if (isMajor) 2.dp.toPx() else 1.dp.toPx()
                    val alphaVal = if (isMajor) 0.9f else if (isMedium) 0.5f else 0.25f

                    val startX = center.x + (radius - tickLength) * kotlin.math.sin(angle).toFloat()
                    val startY = center.y - (radius - tickLength) * kotlin.math.cos(angle).toFloat()
                    val endX = center.x + radius * kotlin.math.sin(angle).toFloat()
                    val endY = center.y - radius * kotlin.math.cos(angle).toFloat()

                    drawLine(
                        color = tickColor.copy(alpha = alphaVal),
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = strokeW
                    )
                }

                // 2. Draw inner concentric guide circles
                drawCircle(
                    color = if (isDark) Color(0xFF223E3B) else Color(0xFFC4D6CE),
                    radius = innerRadius1,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = if (isDark) Color(0xFF1B322E) else Color(0xFFD0E0D8),
                    radius = innerRadius2,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f))
                )

                // 3. Draw dashed crosshair axis lines
                drawLine(
                    color = if (isDark) Color(0xFF223E3B) else Color(0xFFC4D6CE),
                    start = Offset(center.x, center.y - radius),
                    end = Offset(center.x, center.y + radius),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )
                drawLine(
                    color = if (isDark) Color(0xFF223E3B) else Color(0xFFC4D6CE),
                    start = Offset(center.x - radius, center.y),
                    end = Offset(center.x + radius, center.y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )

                // 4. Dynamic Qibla Sector Arc centered at qiblaAngle with 45 degree sweep
                drawArc(
                    color = arrowFrontColor,
                    startAngle = qiblaAngle - 22.5f - 90f,
                    sweepAngle = 45f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius + 4.dp.toPx(), center.y - radius + 4.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size((radius - 4.dp.toPx()) * 2, (radius - 4.dp.toPx()) * 2),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                )

                // Draw indicator dot at exact qiblaAngle on the rim
                val dotAngleRad = (qiblaAngle - 90f) * (kotlin.math.PI / 180.0)
                val dotRadius = radius - 4.dp.toPx()
                val dotX = center.x + dotRadius * kotlin.math.cos(dotAngleRad).toFloat()
                val dotY = center.y + dotRadius * kotlin.math.sin(dotAngleRad).toFloat()
                drawCircle(
                    color = Color(0xFFD9B77A),
                    radius = 4.dp.toPx(),
                    center = Offset(dotX, dotY)
                )
            }

            // Cardinal points (K, G, B, D) moved slightly inward (padding = 28.dp)
            Text(text = stringResource(Res.string.cardinal_north), fontWeight = FontWeight.Bold, color = cardinalColor, fontSize = 15.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 28.dp))
            Text(text = stringResource(Res.string.cardinal_south), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp))
            Text(text = stringResource(Res.string.cardinal_west), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp, modifier = Modifier.align(Alignment.CenterStart).padding(start = 28.dp))
            Text(text = stringResource(Res.string.cardinal_east), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 28.dp))
        }

        // Custom Arrow Pointer matching the attached image, rotating towards qiblaAngle relative to phone heading
        val needleRotation = qiblaAngle - azimuth
        Box(
            modifier = Modifier
                .size(110.dp)
                .rotate(needleRotation),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = center.x
                val cy = center.y
                val size = 64.dp.toPx()

                // Sleek, smooth navigation arrowhead path matching user reference image
                val arrowPath = androidx.compose.ui.graphics.Path().apply {
                    moveTo(cx, cy - size / 2f) // Tip at top
                    lineTo(cx + size * 0.45f, cy + size * 0.35f) // Right base
                    lineTo(cx, cy + size * 0.12f) // Center inner notch
                    lineTo(cx - size * 0.45f, cy + size * 0.35f) // Left base
                    close()
                }

                // Draw subtle shadow
                drawPath(
                    path = arrowPath,
                    color = arrowBackColor.copy(alpha = 0.4f)
                )

                // Draw main arrow
                drawPath(
                    path = arrowPath,
                    color = arrowFrontColor
                )
            }
        }
    }
}

@Preview(name = "Qibla Screen Initial Loading Light")
@Composable
fun QiblaScreenInitialLoadingLightPreview() {
    NurTheme(darkTheme = false) {
        QiblaContent(
            azimuth = 0f,
            qiblaInfo = null,
            screenState = QiblaScreenState.INITIAL_LOADING,
            hasLocationPermission = false,
            onRequestPermission = {}
        )
    }
}

@Preview(name = "Qibla Screen Denied Light")
@Composable
fun QiblaScreenDeniedLightPreview() {
    NurTheme(darkTheme = false) {
        QiblaContent(
            azimuth = 0f,
            qiblaInfo = null,
            screenState = QiblaScreenState.PERMISSION_REQUIRED,
            hasLocationPermission = false,
            onRequestPermission = {}
        )
    }
}

@Preview(name = "Qibla Screen Denied Dark")
@Composable
fun QiblaScreenDeniedDarkPreview() {
    NurTheme(darkTheme = true) {
        QiblaContent(
            azimuth = 0f,
            qiblaInfo = null,
            screenState = QiblaScreenState.PERMISSION_REQUIRED,
            hasLocationPermission = false,
            onRequestPermission = {}
        )
    }
}

@Preview(name = "Qibla Screen Granted Light")
@Composable
fun QiblaScreenGrantedLightPreview() {
    NurTheme(darkTheme = false) {
        QiblaContent(
            azimuth = 12f,
            qiblaInfo = QiblaLocationInfo(
                latitude = 41.0082,
                longitude = 28.9784,
                qiblaAngle = 151.6f,
                directionName = "Güneydoğu",
                distanceInt = 2400,
                locationName = "İstanbul, Türkiye"
            ),
            screenState = QiblaScreenState.COMPASS,
            hasLocationPermission = true,
            onRequestPermission = {}
        )
    }
}

@Preview(name = "Qibla Screen Granted Dark")
@Composable
fun QiblaScreenGrantedDarkPreview() {
    NurTheme(darkTheme = true) {
        QiblaContent(
            azimuth = 12f,
            qiblaInfo = QiblaLocationInfo(
                latitude = 41.0082,
                longitude = 28.9784,
                qiblaAngle = 151.6f,
                directionName = "Güneydoğu",
                distanceInt = 2400,
                locationName = "İstanbul, Türkiye"
            ),
            screenState = QiblaScreenState.COMPASS,
            hasLocationPermission = true,
            onRequestPermission = {}
        )
    }
}
