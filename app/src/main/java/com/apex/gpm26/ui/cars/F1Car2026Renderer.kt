package com.apex.gpm26.ui.cars

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.apex.gpm26.visual.F1Car2026Spec
import com.apex.gpm26.visual.F1Car2026VisualState
import com.apex.gpm26.visual.TyreLivery
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Procedural 2026 FIA Formula 1 Car Renderer.
 *
 * Authentic 2026 technical-regulation silhouettes in Jetpack Compose Canvas:
 * - Shorter, narrower 3400 mm x 1900 mm nimble proportions
 * - Active Aero front & rear wings (animated flap opening between Z-Mode & X-Mode)
 * - 2-element rear wing with sculpted swan-neck pylon and NO lower beam wing
 * - Sculpted undercut coke-bottle sidepods & simplified flat floor with in-washing fences
 * - Carbon-fibre Halo, visible driver helmet + visor, Driver 1/2 T-cam
 * - 18-inch narrower Pirelli tyres with multi-spoke rims, brake calipers & compound sidewall rings
 */
object F1Car2026Renderer {

    private val CarbonDark = Color(0xFF0E1117)
    private val CarbonMid = Color(0xFF1A202C)
    private val CarbonHighlight = Color(0xFF2E384A)
    private val RubberDark = Color(0xFF121418)
    private val RubberMid = Color(0xFF232730)
    private val BrakeGlow = Color(0xFFFF4D00)
    private val CyanFlow = Color(0xFF00D2FF)
    private val OverrideAmber = Color(0xFFF59E0B)
    private val RainCrimson = Color(0xFFFF1E1E)

    fun DrawScope.drawSideProfile(
        state: F1Car2026VisualState,
        bounds: Rect,
        flapOpen: Float = F1Car2026Spec.flapOpening(state.aeroMode),
        showAeroFlow: Boolean = true,
    ) {
        val primary = parseHex(state.primaryHex)
        val secondary = parseHex(state.secondaryHex)
        val accent = parseHex(state.accentHex)
        val tyreRing = Color(TyreLivery.argb(state.tyre))
        val tCam = Color(F1Car2026Spec.tCamArgb(state.isSecondDriver))

        val vw = 1000f
        val vh = 320f
        val s = min(bounds.width / vw, bounds.height / vh)
        val ox = bounds.center.x - (vw * s) / 2f
        val oy = bounds.center.y - (vh * s) / 2f

        fun p(x: Float, y: Float) = Offset(ox + x * s, oy + y * s)

        // 1. Studio ground shadow & subtle livery floor reflection
        val groundY = oy + 266f * s
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent),
                center = Offset(bounds.center.x, groundY + 4f * s),
                radius = 450f * s,
            ),
            topLeft = Offset(ox + 55f * s, groundY - 14f * s),
            size = Size(890f * s, 34f * s),
        )
        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, primary.copy(alpha = 0.16f), accent.copy(alpha = 0.10f), Color.Transparent),
                startX = ox + 100f * s,
                endX = ox + 900f * s,
            ),
            topLeft = Offset(ox + 100f * s, groundY + 4f * s),
            size = Size(800f * s, 16f * s),
        )

        // 2. Active Aero X-Mode / Manual Override Mode airflow streaks
        if (showAeroFlow && (flapOpen > 0.15f || state.overrideActive)) {
            val flowColor = if (state.overrideActive) OverrideAmber else CyanFlow
            val alpha = if (state.overrideActive) 0.55f else 0.42f * flapOpen
            val dash = PathEffect.dashPathEffect(floatArrayOf(24f * s, 14f * s), 0f)
            listOf(92f, 124f, 162f).forEachIndexed { idx, y ->
                val flowPath = Path().apply {
                    moveTo(ox + (890f - idx * 35f) * s, oy + (y + 38f) * s)
                    cubicTo(
                        ox + 680f * s, oy + (y + 10f) * s,
                        ox + 420f * s, oy + (y - 12f) * s,
                        ox + 48f * s, oy + (y - 18f * flapOpen) * s,
                    )
                }
                drawPath(
                    path = flowPath,
                    color = flowColor.copy(alpha = alpha * (1f - idx * 0.18f)),
                    style = Stroke(width = (2.2f - idx * 0.4f) * s, cap = StrokeCap.Round, pathEffect = dash),
                )
            }
        }

        // 3. Exposed carbon simplified 2026 flat floor + in-washing floor fence
        val floorPath = Path().apply {
            moveTo(ox + 170f * s, oy + 246f * s)
            lineTo(ox + 735f * s, oy + 246f * s)
            lineTo(ox + 720f * s, oy + 232f * s)
            lineTo(ox + 220f * s, oy + 230f * s)
            lineTo(ox + 146f * s, oy + 216f * s)
            lineTo(ox + 146f * s, oy + 242f * s)
            close()
        }
        drawPath(
            floorPath,
            brush = Brush.verticalGradient(listOf(CarbonMid, CarbonDark), startY = oy + 216f * s, endY = oy + 248f * s),
        )
        drawLine(
            color = accent.copy(alpha = 0.85f),
            start = p(240f, 245f),
            end = p(720f, 245f),
            strokeWidth = 2.4f * s,
            cap = StrokeCap.Round,
        )
        val fencePath = Path().apply {
            moveTo(ox + 570f * s, oy + 244f * s)
            lineTo(ox + 648f * s, oy + 244f * s)
            lineTo(ox + 634f * s, oy + 216f * s)
            lineTo(ox + 586f * s, oy + 218f * s)
            close()
        }
        drawPath(fencePath, CarbonHighlight)
        drawPath(fencePath, Color.White.copy(alpha = 0.12f), style = Stroke(1.2f * s))

        // 4. 2026 Rear Wing (2-element active aero, sculpted swan-neck pylon, NO lower beam wing!)
        val pylonPath = Path().apply {
            moveTo(ox + 178f * s, oy + 194f * s)
            quadraticTo(ox + 160f * s, oy + 152f * s, ox + 146f * s, oy + 120f * s)
            lineTo(ox + 162f * s, oy + 120f * s)
            quadraticTo(ox + 178f * s, oy + 154f * s, ox + 200f * s, oy + 194f * s)
            close()
        }
        drawPath(pylonPath, CarbonMid)
        drawPath(pylonPath, CarbonHighlight, style = Stroke(1.6f * s))

        val rearEndplate = Path().apply {
            moveTo(ox + 110f * s, oy + 104f * s)
            quadraticTo(ox + 114f * s, oy + 90f * s, ox + 136f * s, oy + 90f * s)
            lineTo(ox + 186f * s, oy + 94f * s)
            lineTo(ox + 192f * s, oy + 150f * s)
            lineTo(ox + 166f * s, oy + 160f * s)
            lineTo(ox + 118f * s, oy + 152f * s)
            close()
        }
        drawPath(rearEndplate, secondary)
        drawPath(rearEndplate, accent.copy(alpha = 0.80f), style = Stroke(2.0f * s))

        val rearMainplane = Path().apply {
            moveTo(ox + 122f * s, oy + 134f * s)
            quadraticTo(ox + 152f * s, oy + 142f * s, ox + 186f * s, oy + 132f * s)
            lineTo(ox + 184f * s, oy + 142f * s)
            quadraticTo(ox + 150f * s, oy + 150f * s, ox + 120f * s, oy + 142f * s)
            close()
        }
        drawPath(rearMainplane, CarbonHighlight)

        val rearFlapPivot = p(178f, 112f)
        val rearFlapRotateDeg = 22f * flapOpen
        withTransform({
            rotate(degrees = rearFlapRotateDeg, pivot = rearFlapPivot)
        }) {
            val upperFlap = Path().apply {
                moveTo(ox + 116f * s, oy + 102f * s)
                quadraticTo(ox + 150f * s, oy + 114f * s, ox + 180f * s, oy + 112f * s)
                lineTo(ox + 180f * s, oy + 122f * s)
                quadraticTo(ox + 148f * s, oy + 124f * s, ox + 114f * s, oy + 112f * s)
                close()
            }
            drawPath(upperFlap, if (flapOpen > 0.5f) CyanFlow.copy(alpha = 0.92f) else primary)
            drawPath(upperFlap, Color.White.copy(alpha = 0.25f), style = Stroke(1.2f * s))
        }

        // Rear crash structure & FIA rain / ERS harvesting LED
        drawRoundRect(
            color = CarbonDark,
            topLeft = p(122f, 200f),
            size = Size(30f * s, 26f * s),
            cornerRadius = CornerRadius(4f * s, 4f * s),
        )
        val ledColor = when {
            state.rainLightOn -> RainCrimson
            state.overrideActive -> OverrideAmber
            else -> RainCrimson.copy(alpha = 0.35f)
        }
        drawRoundRect(
            color = ledColor,
            topLeft = p(123f, 204f),
            size = Size(5f * s, 18f * s),
            cornerRadius = CornerRadius(2f * s, 2f * s),
        )
        if (state.rainLightOn || state.overrideActive) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ledColor.copy(alpha = 0.65f), Color.Transparent),
                    center = p(125f, 213f),
                    radius = 22f * s,
                ),
                radius = 22f * s,
                center = p(125f, 213f),
            )
        }

        // 5. Monocoque, Engine Cover, Shark Fin, Roll Hoop & Sleek 2026 Nose Cone
        val bodyPath = Path().apply {
            moveTo(ox + 912f * s, oy + 210f * s)
            quadraticTo(ox + 870f * s, oy + 194f * s, ox + 780f * s, oy + 182f * s)
            lineTo(ox + 640f * s, oy + 162f * s)
            lineTo(ox + 578f * s, oy + 158f * s)
            lineTo(ox + 536f * s, oy + 166f * s)
            lineTo(ox + 464f * s, oy + 162f * s)
            lineTo(ox + 448f * s, oy + 104f * s)
            lineTo(ox + 414f * s, oy + 102f * s)
            cubicTo(
                ox + 350f * s, oy + 114f * s,
                ox + 286f * s, oy + 136f * s,
                ox + 206f * s, oy + 158f * s,
            )
            lineTo(ox + 160f * s, oy + 188f * s)
            lineTo(ox + 164f * s, oy + 224f * s)
            lineTo(ox + 742f * s, oy + 230f * s)
            quadraticTo(ox + 840f * s, oy + 226f * s, ox + 910f * s, oy + 218f * s)
            close()
        }
        drawPath(
            bodyPath,
            brush = Brush.verticalGradient(
                colors = listOf(lighten(primary, 0.18f), primary, darken(primary, 0.32f)),
                startY = oy + 100f * s,
                endY = oy + 236f * s,
            ),
        )

        val noseAccent = Path().apply {
            moveTo(ox + 912f * s, oy + 210f * s)
            quadraticTo(ox + 868f * s, oy + 195f * s, ox + 782f * s, oy + 183f * s)
            lineTo(ox + 754f * s, oy + 224f * s)
            quadraticTo(ox + 842f * s, oy + 225f * s, ox + 910f * s, oy + 218f * s)
            close()
        }
        drawPath(noseAccent, secondary.copy(alpha = 0.85f))

        // Sculpted 2026 Undercut Sidepod + High Cooling Inlet
        val sidepodPath = Path().apply {
            moveTo(ox + 616f * s, oy + 174f * s)
            lineTo(ox + 574f * s, oy + 170f * s)
            cubicTo(
                ox + 490f * s, oy + 168f * s,
                ox + 370f * s, oy + 178f * s,
                ox + 266f * s, oy + 206f * s,
            )
            lineTo(ox + 268f * s, oy + 226f * s)
            cubicTo(
                ox + 380f * s, oy + 224f * s,
                ox + 510f * s, oy + 216f * s,
                ox + 592f * s, oy + 206f * s,
            )
            lineTo(ox + 616f * s, oy + 190f * s)
            close()
        }
        drawPath(
            sidepodPath,
            brush = Brush.verticalGradient(
                colors = listOf(lighten(primary, 0.28f), primary, darken(primary, 0.42f)),
                startY = oy + 168f * s,
                endY = oy + 228f * s,
            ),
        )
        drawOval(color = CarbonDark, topLeft = p(600f, 174f), size = Size(20f * s, 18f * s))
        val stripePath = Path().apply {
            moveTo(ox + 606f * s, oy + 186f * s)
            cubicTo(
                ox + 495f * s, oy + 184f * s,
                ox + 382f * s, oy + 194f * s,
                ox + 258f * s, oy + 216f * s,
            )
        }
        drawPath(stripePath, accent, style = Stroke(width = 4.2f * s, cap = StrokeCap.Round))

        val ridgePath = Path().apply {
            moveTo(ox + 872f * s, oy + 198f * s)
            lineTo(ox + 638f * s, oy + 164f * s)
            moveTo(ox + 438f * s, oy + 112f * s)
            cubicTo(ox + 360f * s, oy + 124f * s, ox + 296f * s, oy + 144f * s, ox + 218f * s, oy + 166f * s)
        }
        drawPath(ridgePath, Color.White.copy(alpha = 0.26f), style = Stroke(width = 1.8f * s, cap = StrokeCap.Round))

        drawOval(color = CarbonDark, topLeft = p(438f, 108f), size = Size(14f * s, 18f * s))
        drawLine(color = CarbonDark, start = p(430f, 102f), end = p(430f, 84f), strokeWidth = 4.5f * s)
        drawRoundRect(
            color = tCam,
            topLeft = p(414f, 79f),
            size = Size(32f * s, 7.5f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s),
        )

        // 6. Driver Helmet + Visor inside Cockpit & Carbon-Fibre Halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(lighten(accent, 0.25f), accent, darken(accent, 0.35f)),
                center = p(508f, 144f),
                radius = 19f * s,
            ),
            radius = 17.5f * s,
            center = p(505f, 148f),
        )
        val visorPath = Path().apply {
            moveTo(ox + 506f * s, oy + 140f * s)
            quadraticTo(ox + 522f * s, oy + 140f * s, ox + 522f * s, oy + 150f * s)
            lineTo(ox + 507f * s, oy + 152f * s)
            close()
        }
        drawPath(visorPath, Color(0xFF0A101B))
        drawLine(color = CyanFlow.copy(alpha = 0.65f), start = p(509f, 143f), end = p(519f, 144f), strokeWidth = 1.6f * s)

        val haloPath = Path().apply {
            moveTo(ox + 462f * s, oy + 156f * s)
            cubicTo(ox + 498f * s, oy + 124f * s, ox + 558f * s, oy + 122f * s, ox + 592f * s, oy + 158f * s)
        }
        drawPath(haloPath, CarbonDark, style = Stroke(width = 8.5f * s, cap = StrokeCap.Round))
        drawPath(haloPath, CarbonHighlight, style = Stroke(width = 2.2f * s, cap = StrokeCap.Round))

        // 7. 2026 Active Aero Front Wing
        val fwMain = Path().apply {
            moveTo(ox + 852f * s, oy + 244f * s)
            lineTo(ox + 952f * s, oy + 244f * s)
            lineTo(ox + 944f * s, oy + 234f * s)
            lineTo(ox + 860f * s, oy + 232f * s)
            close()
        }
        drawPath(fwMain, CarbonMid)

        val fwPivot = p(932f, 234f)
        withTransform({
            rotate(degrees = 16f * flapOpen, pivot = fwPivot)
        }) {
            val fwFlap = Path().apply {
                moveTo(ox + 864f * s, oy + 226f * s)
                lineTo(ox + 938f * s, oy + 232f * s)
                lineTo(ox + 934f * s, oy + 222f * s)
                lineTo(ox + 872f * s, oy + 214f * s)
                close()
            }
            drawPath(fwFlap, if (flapOpen > 0.5f) CyanFlow.copy(alpha = 0.85f) else secondary)
        }

        val fwEndplate = Path().apply {
            moveTo(ox + 858f * s, oy + 246f * s)
            lineTo(ox + 944f * s, oy + 246f * s)
            quadraticTo(ox + 952f * s, oy + 230f * s, ox + 930f * s, oy + 214f * s)
            lineTo(ox + 882f * s, oy + 206f * s)
            lineTo(ox + 858f * s, oy + 228f * s)
            close()
        }
        drawPath(fwEndplate, primary.copy(alpha = 0.92f))
        drawPath(fwEndplate, accent, style = Stroke(width = 2.0f * s, join = StrokeJoin.Round))

        // 8. 2026 18-inch Narrower Pirelli Wheels
        drawSideWheel(
            center = p(222f, 212f),
            radius = 54f * s,
            tyreRing = tyreRing,
            braking = state.brakingIntensity * 0.7f,
            accent = accent,
        )
        drawSideWheel(
            center = p(796f, 214f),
            radius = 52f * s,
            tyreRing = tyreRing,
            braking = state.brakingIntensity,
            accent = accent,
        )
    }

    private fun DrawScope.drawSideWheel(
        center: Offset,
        radius: Float,
        tyreRing: Color,
        braking: Float,
        accent: Color,
    ) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(RubberMid, RubberDark, Color(0xFF0A0C10)),
                center = Offset(center.x - radius * 0.14f, center.y - radius * 0.18f),
                radius = radius * 1.1f,
            ),
            radius = radius,
            center = center,
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = radius * 0.96f,
            center = center,
            style = Stroke(width = radius * 0.04f),
        )
        drawCircle(
            color = tyreRing,
            radius = radius * 0.79f,
            center = center,
            style = Stroke(width = radius * 0.085f),
        )
        val rimR = radius * 0.63f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF2B3240), Color(0xFF131720), Color(0xFF0B0D12)),
                center = center,
                radius = rimR,
            ),
            radius = rimR,
            center = center,
        )
        if (braking > 0.08f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(BrakeGlow.copy(alpha = 0.75f * braking), Color.Transparent),
                    center = center,
                    radius = rimR * 0.85f,
                ),
                radius = rimR * 0.85f,
                center = center,
            )
        }
        drawArc(
            color = if (braking > 0.25f) BrakeGlow else accent.copy(alpha = 0.75f),
            startAngle = 145f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(center.x - rimR * 0.72f, center.y - rimR * 0.72f),
            size = Size(rimR * 1.44f, rimR * 1.44f),
            style = Stroke(width = radius * 0.10f, cap = StrokeCap.Round),
        )
        for (i in 0 until 10) {
            val rad = (i * 36.0) * PI / 180.0
            val sx = center.x + cos(rad).toFloat() * rimR * 0.26f
            val sy = center.y + sin(rad).toFloat() * rimR * 0.26f
            val ex = center.x + cos(rad).toFloat() * rimR * 0.94f
            val ey = center.y + sin(rad).toFloat() * rimR * 0.94f
            drawLine(
                color = Color(0xFF3E485B),
                start = Offset(sx, sy),
                end = Offset(ex, ey),
                strokeWidth = radius * 0.048f,
                cap = StrokeCap.Round,
            )
        }
        drawCircle(color = Color(0xFF4B5568), radius = rimR, center = center, style = Stroke(radius * 0.04f))
        drawCircle(color = Color(0xFF0B0E14), radius = rimR * 0.26f, center = center)
        drawCircle(color = accent, radius = rimR * 0.14f, center = center)
    }

    fun DrawScope.drawTopDown(
        state: F1Car2026VisualState,
        center: Offset,
        lengthPx: Float,
        headingDeg: Float = 0f,
        flapOpen: Float = F1Car2026Spec.flapOpening(state.aeroMode),
        highDetail: Boolean = true,
    ) {
        val primary = parseHex(state.primaryHex)
        val secondary = parseHex(state.secondaryHex)
        val accent = parseHex(state.accentHex)
        val tyreRing = Color(TyreLivery.argb(state.tyre))
        val tCam = Color(F1Car2026Spec.tCamArgb(state.isSecondDriver))

        val L = lengthPx
        fun pt(nx: Float, ny: Float) = Offset(nx * L, ny * L)

        withTransform({
            translate(center.x, center.y)
            rotate(degrees = headingDeg, pivot = Offset.Zero)
        }) {
            if (state.overrideActive) {
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(OverrideAmber.copy(alpha = 0.45f), Color.Transparent),
                        center = Offset.Zero,
                        radius = L * 0.56f,
                    ),
                    topLeft = Offset(-L * 0.34f, -L * 0.56f),
                    size = Size(L * 0.68f, L * 1.12f),
                )
            } else if (flapOpen > 0.5f && !highDetail) {
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(CyanFlow.copy(alpha = 0.72f), Color.Transparent),
                        startY = L * 0.46f,
                        endY = L * 0.76f,
                    ),
                    start = pt(-0.07f, 0.47f),
                    end = pt(-0.07f, 0.76f),
                    strokeWidth = L * 0.025f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    brush = Brush.verticalGradient(
                        colors = listOf(CyanFlow.copy(alpha = 0.72f), Color.Transparent),
                        startY = L * 0.46f,
                        endY = L * 0.76f,
                    ),
                    start = pt(0.07f, 0.47f),
                    end = pt(0.07f, 0.76f),
                    strokeWidth = L * 0.025f,
                    cap = StrokeCap.Round,
                )
            }

            if (highDetail) {
                drawOval(
                    color = Color.Black.copy(alpha = 0.50f),
                    topLeft = Offset(-L * 0.22f, -L * 0.49f),
                    size = Size(L * 0.44f, L * 1.00f),
                )
            }

            val armW = L * 0.015f
            listOf(-1f, 1f).forEach { side ->
                drawLine(CarbonHighlight, pt(side * 0.03f, -0.32f), pt(side * 0.145f, -0.285f), strokeWidth = armW)
                drawLine(CarbonHighlight, pt(side * 0.04f, -0.23f), pt(side * 0.145f, -0.275f), strokeWidth = armW)
                drawLine(CarbonHighlight, pt(side * 0.04f, 0.26f), pt(side * 0.145f, 0.31f), strokeWidth = armW)
                drawLine(CarbonHighlight, pt(side * 0.035f, 0.36f), pt(side * 0.145f, 0.32f), strokeWidth = armW)
            }

            val floor = Path().apply {
                moveTo(pt(-0.145f, -0.14f).x, pt(-0.145f, -0.14f).y)
                lineTo(pt(0.145f, -0.14f).x, pt(0.145f, -0.14f).y)
                lineTo(pt(0.155f, 0.24f).x, pt(0.155f, 0.24f).y)
                lineTo(pt(0.095f, 0.39f).x, pt(0.095f, 0.39f).y)
                lineTo(pt(-0.095f, 0.39f).x, pt(-0.095f, 0.39f).y)
                lineTo(pt(-0.155f, 0.24f).x, pt(-0.155f, 0.24f).y)
                close()
            }
            drawPath(floor, CarbonDark)
            if (highDetail) {
                drawPath(floor, CarbonHighlight, style = Stroke(L * 0.005f))
                drawLine(accent.copy(alpha = 0.7f), pt(-0.150f, -0.06f), pt(-0.152f, 0.20f), strokeWidth = L * 0.007f)
                drawLine(accent.copy(alpha = 0.7f), pt(0.150f, -0.06f), pt(0.152f, 0.20f), strokeWidth = L * 0.007f)
            }

            val fwSpan = 0.168f
            val fwPath = Path().apply {
                moveTo(pt(-fwSpan, -0.43f).x, pt(-fwSpan, -0.43f).y)
                quadraticTo(0f, -0.495f * L, pt(fwSpan, -0.43f).x, pt(fwSpan, -0.43f).y)
                lineTo(pt(fwSpan * 0.94f, -0.365f).x, pt(fwSpan * 0.94f, -0.365f).y)
                quadraticTo(0f, -0.415f * L, pt(-fwSpan * 0.94f, -0.365f).x, pt(-fwSpan * 0.94f, -0.365f).y)
                close()
            }
            drawPath(fwPath, secondary)
            val fwSlotColor = if (flapOpen > 0.5f) CyanFlow.copy(alpha = 0.85f) else CarbonDark
            drawLine(
                fwSlotColor,
                pt(-fwSpan * 0.88f, -0.395f + flapOpen * 0.008f),
                pt(fwSpan * 0.88f, -0.395f + flapOpen * 0.008f),
                strokeWidth = L * (0.008f + flapOpen * 0.006f),
            )
            listOf(-1f, 1f).forEach { side ->
                drawRoundRect(
                    color = accent,
                    topLeft = Offset((side * fwSpan - 0.011f) * L, -0.445f * L),
                    size = Size(0.022f * L, 0.090f * L),
                    cornerRadius = CornerRadius(0.008f * L, 0.008f * L),
                )
            }

            drawTopWheel(pt(-0.156f, -0.275f), width = L * 0.068f, height = L * 0.145f, tyreRing = tyreRing, highDetail = highDetail)
            drawTopWheel(pt(0.156f, -0.275f), width = L * 0.068f, height = L * 0.145f, tyreRing = tyreRing, highDetail = highDetail)
            drawTopWheel(pt(-0.152f, 0.315f), width = L * 0.084f, height = L * 0.152f, tyreRing = tyreRing, highDetail = highDetail)
            drawTopWheel(pt(0.152f, 0.315f), width = L * 0.084f, height = L * 0.152f, tyreRing = tyreRing, highDetail = highDetail)

            val bodywork = Path().apply {
                moveTo(0f, -0.485f * L)
                cubicTo(0.036f * L, -0.42f * L, 0.048f * L, -0.25f * L, 0.060f * L, -0.15f * L)
                cubicTo(0.138f * L, -0.12f * L, 0.148f * L, 0.04f * L, 0.105f * L, 0.19f * L)
                cubicTo(0.072f * L, 0.29f * L, 0.042f * L, 0.36f * L, 0.022f * L, 0.42f * L)
                lineTo(-0.022f * L, 0.42f * L)
                cubicTo(-0.042f * L, 0.36f * L, -0.072f * L, 0.29f * L, -0.105f * L, 0.19f * L)
                cubicTo(-0.148f * L, 0.04f * L, -0.138f * L, -0.12f * L, -0.060f * L, -0.15f * L)
                cubicTo(-0.048f * L, -0.25f * L, -0.036f * L, -0.42f * L, 0f, -0.485f * L)
                close()
            }
            drawPath(
                bodywork,
                brush = Brush.horizontalGradient(
                    colors = listOf(darken(primary, 0.25f), lighten(primary, 0.15f), primary, darken(primary, 0.28f)),
                    startX = -0.15f * L,
                    endX = 0.15f * L,
                ),
            )
            if (highDetail) {
                listOf(-1f, 1f).forEach { side ->
                    drawLine(
                        accent,
                        pt(side * 0.072f, -0.12f),
                        pt(side * 0.065f, 0.24f),
                        strokeWidth = L * 0.011f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            drawLine(
                color = secondary.copy(alpha = 0.85f),
                start = pt(0f, -0.47f),
                end = pt(0f, -0.18f),
                strokeWidth = L * 0.022f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color.White.copy(alpha = 0.24f),
                start = pt(0f, 0.09f),
                end = pt(0f, 0.39f),
                strokeWidth = L * 0.009f,
                cap = StrokeCap.Round,
            )

            drawOval(
                color = CarbonDark,
                topLeft = Offset(-0.042f * L, -0.095f * L),
                size = Size(0.084f * L, 0.145f * L),
            )
            drawCircle(color = accent, radius = 0.032f * L, center = pt(0f, -0.018f))
            drawArc(
                color = Color(0xFF0A101B),
                startAngle = 215f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(-0.028f * L, -0.048f * L),
                size = Size(0.056f * L, 0.056f * L),
                style = Stroke(width = 0.013f * L, cap = StrokeCap.Round),
            )
            val haloLoop = Path().apply {
                moveTo(0f, -0.125f * L)
                lineTo(0f, -0.075f * L)
                moveTo(-0.044f * L, 0.035f * L)
                cubicTo(-0.050f * L, -0.055f * L, -0.022f * L, -0.085f * L, 0f, -0.085f * L)
                cubicTo(0.022f * L, -0.085f * L, 0.050f * L, -0.055f * L, 0.044f * L, 0.035f * L)
            }
            drawPath(haloLoop, CarbonMid, style = Stroke(width = L * 0.015f, cap = StrokeCap.Round))
            drawRoundRect(
                color = tCam,
                topLeft = Offset(-0.028f * L, 0.068f * L),
                size = Size(0.056f * L, 0.013f * L),
                cornerRadius = CornerRadius(0.004f * L, 0.004f * L),
            )

            val rwSpan = 0.112f
            drawRoundRect(
                color = secondary,
                topLeft = Offset(-rwSpan * L, 0.415f * L),
                size = Size(rwSpan * 2f * L, 0.044f * L),
                cornerRadius = CornerRadius(0.006f * L, 0.006f * L),
            )
            val flapGap = flapOpen * 0.016f
            drawRoundRect(
                color = if (flapOpen > 0.5f) CyanFlow else primary,
                topLeft = Offset(-rwSpan * 0.96f * L, (0.448f + flapGap) * L),
                size = Size(rwSpan * 1.92f * L, 0.028f * L),
                cornerRadius = CornerRadius(0.005f * L, 0.005f * L),
            )
            listOf(-1f, 1f).forEach { side ->
                drawRoundRect(
                    color = accent,
                    topLeft = Offset((side * rwSpan - 0.009f) * L, 0.408f * L),
                    size = Size(0.018f * L, 0.078f * L),
                    cornerRadius = CornerRadius(0.005f * L, 0.005f * L),
                )
            }
            if (state.rainLightOn || state.overrideActive) {
                val led = if (state.rainLightOn) RainCrimson else OverrideAmber
                drawCircle(color = led, radius = L * 0.013f, center = pt(0f, 0.486f))
            }
        }
    }

    private fun DrawScope.drawTopWheel(
        center: Offset,
        width: Float,
        height: Float,
        tyreRing: Color,
        highDetail: Boolean,
    ) {
        val left = center.x - width / 2f
        val top = center.y - height / 2f
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(RubberDark, RubberMid, RubberDark),
                startX = left,
                endX = left + width,
            ),
            topLeft = Offset(left, top),
            size = Size(width, height),
            cornerRadius = CornerRadius(width * 0.28f, width * 0.28f),
        )
        val stripeX = if (center.x < 0f) left + width * 0.10f else left + width * 0.78f
        drawRoundRect(
            color = tyreRing,
            topLeft = Offset(stripeX, top + height * 0.10f),
            size = Size(width * 0.13f, height * 0.80f),
            cornerRadius = CornerRadius(width * 0.06f, width * 0.06f),
        )
        if (highDetail) {
            drawRoundRect(
                color = Color.White.copy(alpha = 0.09f),
                topLeft = Offset(left + width * 0.34f, top + height * 0.08f),
                size = Size(width * 0.24f, height * 0.84f),
                cornerRadius = CornerRadius(width * 0.12f, width * 0.12f),
            )
        }
    }

    fun parseHex(hex: String): Color {
        val clean = hex.removePrefix("#")
        return runCatching { Color(0xFF000000 or clean.toLong(16)) }.getOrElse { Color(0xFFE10600) }
    }

    private fun lighten(c: Color, factor: Float): Color = Color(
        red = (c.red + (1f - c.red) * factor).coerceIn(0f, 1f),
        green = (c.green + (1f - c.green) * factor).coerceIn(0f, 1f),
        blue = (c.blue + (1f - c.blue) * factor).coerceIn(0f, 1f),
        alpha = c.alpha,
    )

    private fun darken(c: Color, factor: Float): Color = Color(
        red = (c.red * (1f - factor)).coerceIn(0f, 1f),
        green = (c.green * (1f - factor)).coerceIn(0f, 1f),
        blue = (c.blue * (1f - factor)).coerceIn(0f, 1f),
        alpha = c.alpha,
    )
}
