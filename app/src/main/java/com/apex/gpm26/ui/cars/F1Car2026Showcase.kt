package com.apex.gpm26.ui.cars

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apex.gpm26.model.AeroMode
import com.apex.gpm26.ui.cars.F1Car2026Renderer.drawSideProfile
import com.apex.gpm26.ui.cars.F1Car2026Renderer.drawTopDown
import com.apex.gpm26.ui.components.OpenWheelCarView
import com.apex.gpm26.ui.theme.BroadcastWhite
import com.apex.gpm26.ui.theme.CardShape
import com.apex.gpm26.ui.theme.HairlineBorder
import com.apex.gpm26.ui.theme.MutedSlate
import com.apex.gpm26.ui.theme.OverrideAmber
import com.apex.gpm26.ui.theme.StudioFloorGradient
import com.apex.gpm26.ui.theme.TelemetryCyan
import com.apex.gpm26.ui.theme.TimingDense
import com.apex.gpm26.visual.F1Car2026Spec
import com.apex.gpm26.visual.F1Car2026VisualState
import com.apex.gpm26.visual.TyreLivery

enum class CarCameraAngle(val label: String) {
    SIDE_STUDIO("SIDE STUDIO"),
    TOP_DOWN("TOP-DOWN"),
    ORBIT_3D("3D ORBIT"),
}

@Composable
fun F1Car2026Stage(
    state: F1Car2026VisualState,
    angle: CarCameraAngle = CarCameraAngle.SIDE_STUDIO,
    yawDeg: Float = 26f,
    elevationDeg: Float = 28f,
    height: Dp = 230.dp,
    showHudBadges: Boolean = true,
    onOrbitDrag: ((dx: Float, dy: Float) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val animatedFlap by animateFloatAsState(
        targetValue = F1Car2026Spec.flapOpening(state.aeroMode),
        animationSpec = tween(durationMillis = 360),
        label = "active_aero_flap",
    )
    val primaryColor = F1Car2026Renderer.parseHex(state.primaryHex)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CardShape)
            .background(StudioFloorGradient)
            .border(1.dp, HairlineBorder, CardShape),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.52f, size.height * 0.45f),
                    radius = size.maxDimension * 0.55f,
                ),
                radius = size.maxDimension * 0.55f,
                center = Offset(size.width * 0.52f, size.height * 0.45f),
            )
            val step = 28.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(Color.White.copy(alpha = 0.03f), Offset(x, 0f), Offset(x, size.height), 1f)
                x += step
            }
            var y = step
            while (y < size.height) {
                drawLine(Color.White.copy(alpha = 0.03f), Offset(0f, y), Offset(size.width, y), 1f)
                y += step
            }
        }

        when (angle) {
            CarCameraAngle.SIDE_STUDIO -> {
                Canvas(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 14.dp)) {
                    drawSideProfile(
                        state = state,
                        bounds = Rect(0f, 0f, size.width, size.height),
                        flapOpen = animatedFlap,
                        showAeroFlow = true,
                    )
                }
            }
            CarCameraAngle.TOP_DOWN -> {
                Canvas(Modifier.fillMaxSize().padding(14.dp)) {
                    drawTopDown(
                        state = state,
                        center = Offset(size.width / 2f, size.height / 2f),
                        lengthPx = size.width * 0.78f,
                        headingDeg = 90f,
                        flapOpen = animatedFlap,
                        highDetail = true,
                    )
                }
            }
            CarCameraAngle.ORBIT_3D -> {
                OpenWheelCarView(
                    primary = primaryColor,
                    secondary = F1Car2026Renderer.parseHex(state.secondaryHex),
                    accent = F1Car2026Renderer.parseHex(state.accentHex),
                    tyre = Color(TyreLivery.argb(state.tyre)),
                    yawDeg = yawDeg,
                    elevationDeg = elevationDeg,
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                    onDrag = onOrbitDrag,
                )
            }
        }

        if (showHudBadges) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StudioHudPill(
                    text = if (state.aeroMode == AeroMode.X_MODE) "X-MODE OPEN" else "Z-MODE DOWNFORCE",
                    color = if (state.aeroMode == AeroMode.X_MODE) TelemetryCyan else MutedSlate,
                )
                if (state.overrideActive) {
                    StudioHudPill(text = "MOM 350 kW", color = OverrideAmber)
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "FIA 2026 · 3400×1900 mm",
                    style = TimingDense,
                    color = MutedSlate.copy(alpha = 0.85f),
                )
                StudioHudPill(
                    text = "${F1Car2026Spec.pirelliLetter(state.tyre)} · ${state.tyre.code}",
                    color = Color(TyreLivery.argb(state.tyre)),
                )
            }
        }
    }
}

@Composable
private fun StudioHudPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            color = if (color == MutedSlate) BroadcastWhite else color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp,
        )
    }
}

@Composable
fun F1Car2026MiniSide(
    primaryHex: String,
    secondaryHex: String,
    accentHex: String,
    modifier: Modifier = Modifier,
) {
    val state = F1Car2026VisualState(
        primaryHex = primaryHex,
        secondaryHex = secondaryHex,
        accentHex = accentHex,
    )
    Canvas(modifier) {
        drawSideProfile(
            state = state,
            bounds = Rect(0f, 0f, size.width, size.height),
            flapOpen = 0f,
            showAeroFlow = false,
        )
    }
}
