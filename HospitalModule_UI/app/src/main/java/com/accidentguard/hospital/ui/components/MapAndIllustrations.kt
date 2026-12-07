package com.accidentguard.hospital.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospital.theme.DangerRed
import com.accidentguard.hospital.theme.DarkPurple
import com.accidentguard.hospital.theme.LightPurple
import com.accidentguard.hospital.theme.PrimaryPurple
import com.accidentguard.hospital.theme.TextPrimary
import com.accidentguard.hospital.theme.White
import kotlin.math.roundToInt

@Composable
fun AccidentShieldLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val shieldPath = Path().apply {
            moveTo(w * 0.5f, h * 0.06f)
            lineTo(w * 0.88f, h * 0.20f)
            lineTo(w * 0.88f, h * 0.52f)
            cubicTo(
                w * 0.88f, h * 0.74f,
                w * 0.70f, h * 0.88f,
                w * 0.5f, h * 0.95f
            )
            cubicTo(
                w * 0.30f, h * 0.88f,
                w * 0.12f, h * 0.74f,
                w * 0.12f, h * 0.52f
            )
            lineTo(w * 0.12f, h * 0.20f)
            close()
        }

        // Outer purple shield
        drawPath(
            path = shieldPath,
            color = PrimaryPurple
        )
        drawPath(
            path = shieldPath,
            color = DarkPurple,
            style = Stroke(width = w * 0.05f, join = StrokeJoin.Round)
        )

        // Inner white shield
        val innerShield = Path().apply {
            moveTo(w * 0.5f, h * 0.16f)
            lineTo(w * 0.78f, h * 0.27f)
            lineTo(w * 0.78f, h * 0.51f)
            cubicTo(
                w * 0.78f, h * 0.68f,
                w * 0.64f, h * 0.79f,
                w * 0.5f, h * 0.85f
            )
            cubicTo(
                w * 0.36f, h * 0.79f,
                w * 0.22f, h * 0.68f,
                w * 0.22f, h * 0.51f
            )
            lineTo(w * 0.22f, h * 0.27f)
            close()
        }
        drawPath(path = innerShield, color = White)

        // Medical cross inside shield
        val crossBarW = w * 0.11f
        val crossLen = w * 0.34f
        drawRoundRect(
            color = PrimaryPurple,
            topLeft = Offset((w - crossBarW) / 2f, h * 0.50f - crossLen / 2f),
            size = Size(crossBarW, crossLen),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = PrimaryPurple,
            topLeft = Offset((w - crossLen) / 2f, h * 0.50f - crossBarW / 2f),
            size = Size(crossLen, crossBarW),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

@Composable
fun HospitalSplashIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Ground strip
        drawRoundRect(
            color = Color(0xFFD5C4F7),
            topLeft = Offset(w * 0.04f, h * 0.82f),
            size = Size(w * 0.92f, h * 0.08f),
            cornerRadius = CornerRadius(24f, 24f)
        )

        // Left & right bushes
        drawCircle(color = Color(0xFF81C784), radius = h * 0.10f, center = Offset(w * 0.14f, h * 0.76f))
        drawCircle(color = Color(0xFF66BB6A), radius = h * 0.08f, center = Offset(w * 0.19f, h * 0.78f))
        drawCircle(color = Color(0xFF81C784), radius = h * 0.11f, center = Offset(w * 0.84f, h * 0.75f))
        drawCircle(color = Color(0xFF66BB6A), radius = h * 0.08f, center = Offset(w * 0.78f, h * 0.78f))

        // Side wings of hospital
        drawRoundRect(
            color = Color(0xFFE3ECFA),
            topLeft = Offset(w * 0.20f, h * 0.36f),
            size = Size(w * 0.60f, h * 0.46f),
            cornerRadius = CornerRadius(16f, 16f)
        )

        // Center tall hospital building
        drawRoundRect(
            color = White,
            topLeft = Offset(w * 0.32f, h * 0.18f),
            size = Size(w * 0.36f, h * 0.64f),
            cornerRadius = CornerRadius(14f, 14f)
        )

        // Hospital roof sign bar
        drawRoundRect(
            color = Color(0xFF3B82F6),
            topLeft = Offset(w * 0.36f, h * 0.24f),
            size = Size(w * 0.28f, h * 0.10f),
            cornerRadius = CornerRadius(8f, 8f)
        )

        // Red cross on roof badge
        drawCircle(color = White, radius = h * 0.09f, center = Offset(w * 0.50f, h * 0.13f))
        drawRect(
            color = DangerRed,
            topLeft = Offset(w * 0.492f, h * 0.085f),
            size = Size(w * 0.016f, h * 0.09f)
        )
        drawRect(
            color = DangerRed,
            topLeft = Offset(w * 0.468f, h * 0.120f),
            size = Size(w * 0.064f, h * 0.020f)
        )

        // Hospital windows grid
        val winColor = Color(0xFF93C5FD)
        for (row in 0..1) {
            for (col in 0..2) {
                drawRoundRect(
                    color = winColor,
                    topLeft = Offset(w * (0.36f + col * 0.10f), h * (0.39f + row * 0.13f)),
                    size = Size(w * 0.07f, h * 0.08f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
        // Side wing windows
        for (row in 0..1) {
            drawRoundRect(
                color = winColor,
                topLeft = Offset(w * 0.23f, h * (0.44f + row * 0.14f)),
                size = Size(w * 0.06f, h * 0.08f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = winColor,
                topLeft = Offset(w * 0.71f, h * (0.44f + row * 0.14f)),
                size = Size(w * 0.06f, h * 0.08f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        // Entrance door
        drawRoundRect(
            color = PrimaryPurple,
            topLeft = Offset(w * 0.45f, h * 0.67f),
            size = Size(w * 0.10f, h * 0.15f),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Ambulance in foreground left
        val ambX = w * 0.16f
        val ambY = h * 0.64f
        val ambW = w * 0.28f
        val ambH = h * 0.18f
        drawRoundRect(
            color = White,
            topLeft = Offset(ambX, ambY),
            size = Size(ambW * 0.72f, ambH),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(
            color = Color(0xFFF1F5F9),
            topLeft = Offset(ambX + ambW * 0.68f, ambY + ambH * 0.26f),
            size = Size(ambW * 0.30f, ambH * 0.74f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        // Cab windshield
        drawRoundRect(
            color = Color(0xFF60A5FA),
            topLeft = Offset(ambX + ambW * 0.74f, ambY + ambH * 0.34f),
            size = Size(ambW * 0.18f, ambH * 0.32f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Siren on top
        drawRoundRect(
            color = DangerRed,
            topLeft = Offset(ambX + ambW * 0.36f, ambY - h * 0.03f),
            size = Size(ambW * 0.12f, h * 0.035f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Red stripe & cross on ambulance
        drawRect(
            color = DangerRed,
            topLeft = Offset(ambX + ambW * 0.05f, ambY + ambH * 0.68f),
            size = Size(ambW * 0.62f, ambH * 0.12f)
        )
        drawRect(
            color = DangerRed,
            topLeft = Offset(ambX + ambW * 0.31f, ambY + ambH * 0.18f),
            size = Size(ambW * 0.07f, ambH * 0.40f)
        )
        drawRect(
            color = DangerRed,
            topLeft = Offset(ambX + ambW * 0.23f, ambY + ambH * 0.32f),
            size = Size(ambW * 0.23f, ambH * 0.13f)
        )
        // Wheels
        drawCircle(color = Color(0xFF1E293B), radius = h * 0.042f, center = Offset(ambX + ambW * 0.20f, ambY + ambH))
        drawCircle(color = Color(0xFFCBD5E1), radius = h * 0.018f, center = Offset(ambX + ambW * 0.20f, ambY + ambH))
        drawCircle(color = Color(0xFF1E293B), radius = h * 0.042f, center = Offset(ambX + ambW * 0.80f, ambY + ambH))
        drawCircle(color = Color(0xFFCBD5E1), radius = h * 0.018f, center = Offset(ambX + ambW * 0.80f, ambY + ambH))
    }
}

@Composable
fun InAppMapCanvas(
    accidentLabel: String,
    hospitalLabel: String,
    modifier: Modifier = Modifier,
    zoomLevel: Float = 1f,
    panOffset: Offset = Offset.Zero,
    interactive: Boolean = false,
    showRoute: Boolean = true,
    onPanChange: (Offset) -> Unit = {}
) {
    val gestureModifier = if (interactive) {
        modifier.pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                onPanChange(dragAmount)
            }
        }
    } else {
        modifier
    }

    Box(
        modifier = gestureModifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFEDF4E8))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            fun transform(xRatio: Float, yRatio: Float): Offset {
                val baseX = w * xRatio
                val baseY = h * yRatio
                return Offset(
                    x = cx + (baseX - cx) * zoomLevel + panOffset.x,
                    y = cy + (baseY - cy) * zoomLevel + panOffset.y
                )
            }

            // Park / green zones
            val park1 = transform(0.08f, 0.14f)
            drawRoundRect(
                color = Color(0xFFD5E9C9),
                topLeft = park1,
                size = Size(w * 0.28f * zoomLevel, h * 0.22f * zoomLevel),
                cornerRadius = CornerRadius(18f, 18f)
            )
            val park2 = transform(0.60f, 0.62f)
            drawRoundRect(
                color = Color(0xFFD5E9C9),
                topLeft = park2,
                size = Size(w * 0.30f * zoomLevel, h * 0.24f * zoomLevel),
                cornerRadius = CornerRadius(18f, 18f)
            )
            // Water lake patch (Bhopal lake flavor)
            val lake = transform(0.04f, 0.72f)
            drawRoundRect(
                color = Color(0xFFCDE5F8),
                topLeft = lake,
                size = Size(w * 0.24f * zoomLevel, h * 0.16f * zoomLevel),
                cornerRadius = CornerRadius(24f, 24f)
            )

            // Secondary grid streets
            val roadColor = Color(0xFFFFFFFF)
            val secondaryStroke = 7f * zoomLevel.coerceIn(0.8f, 2.2f)
            val primaryStroke = 13f * zoomLevel.coerceIn(0.8f, 2.2f)

            listOf(
                Pair(0.0f to 0.28f, 1.0f to 0.20f),
                Pair(0.0f to 0.54f, 1.0f to 0.48f),
                Pair(0.0f to 0.80f, 1.0f to 0.76f),
                Pair(0.24f to 0.0f, 0.30f to 1.0f),
                Pair(0.56f to 0.0f, 0.50f to 1.0f),
                Pair(0.82f to 0.0f, 0.88f to 1.0f)
            ).forEach { (start, end) ->
                drawLine(
                    color = roadColor,
                    start = transform(start.first, start.second),
                    end = transform(end.first, end.second),
                    strokeWidth = secondaryStroke,
                    cap = StrokeCap.Round
                )
            }

            // Major arterial road
            val mainRoadPath = Path().apply {
                val p0 = transform(0.08f, 0.88f)
                val p1 = transform(0.32f, 0.62f)
                val p2 = transform(0.45f, 0.42f)
                val p3 = transform(0.78f, 0.22f)
                val p4 = transform(0.96f, 0.12f)
                moveTo(p0.x, p0.y)
                lineTo(p1.x, p1.y)
                lineTo(p2.x, p2.y)
                lineTo(p3.x, p3.y)
                lineTo(p4.x, p4.y)
            }
            drawPath(
                path = mainRoadPath,
                color = Color(0xFFFDF6DC),
                style = Stroke(width = primaryStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            if (showRoute) {
                val accidentPos = transform(0.26f, 0.68f)
                val turn1 = transform(0.42f, 0.56f)
                val turn2 = transform(0.48f, 0.39f)
                val turn3 = transform(0.68f, 0.31f)
                val hospitalPos = transform(0.75f, 0.23f)

                val routePath = Path().apply {
                    moveTo(accidentPos.x, accidentPos.y)
                    lineTo(turn1.x, turn1.y)
                    lineTo(turn2.x, turn2.y)
                    lineTo(turn3.x, turn3.y)
                    lineTo(hospitalPos.x, hospitalPos.y)
                }

                // Route outer glow
                drawPath(
                    path = routePath,
                    color = PrimaryPurple.copy(alpha = 0.22f),
                    style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                // Route inner line
                drawPath(
                    path = routePath,
                    color = PrimaryPurple,
                    style = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Accident pulse circle
                drawCircle(
                    color = DangerRed.copy(alpha = 0.22f),
                    radius = 22f,
                    center = accidentPos
                )
                // Hospital pulse circle
                drawCircle(
                    color = PrimaryPurple.copy(alpha = 0.22f),
                    radius = 22f,
                    center = hospitalPos
                )
            } else {
                val centerAccident = transform(0.50f, 0.48f)
                drawCircle(
                    color = DangerRed.copy(alpha = 0.20f),
                    radius = 28f,
                    center = centerAccident
                )
            }
        }

        // Compose overlays for crisp marker pins and labels
        if (showRoute) {
            // Accident Site Pin (bottom-left-ish)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Accident marker
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 18.dp, bottom = 52.dp)
                        .offset {
                            IntOffset(
                                (panOffset.x * 0.8f).roundToInt(),
                                (panOffset.y * 0.8f).roundToInt()
                            )
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(DangerRed, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = "Accident Site",
                            tint = White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = White,
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = accidentLabel,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Hospital marker
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 24.dp, end = 24.dp)
                        .offset {
                            IntOffset(
                                (panOffset.x * 0.8f).roundToInt(),
                                (panOffset.y * 0.8f).roundToInt()
                            )
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = White,
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = hospitalLabel,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(34.dp)
                            .background(PrimaryPurple, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalHospital,
                            contentDescription = "Hospital",
                            tint = White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        } else {
            // Single centered accident pin for preview card
            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(DangerRed, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "Accident Site",
                        tint = White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
