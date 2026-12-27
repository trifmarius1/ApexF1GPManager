package com.apex.gpm26.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── 2026 Motorsport Telemetry & Pit Wall Palette ─────────────────────────────
val CarbonObsidian = Color(0xFF090B10)
val GraphiteSurface = Color(0xFF12161F)
val GraphiteElevated = Color(0xFF181E2A)
val GraphiteHighest = Color(0xFF212938)
val HairlineBorder = Color(0xFF242D3E)
val HairlineSubtle = Color(0xFF1B2230)

val F1Crimson = Color(0xFFE10600)
val TelemetryCyan = Color(0xFF00D2FF)
val ErsElectricLime = Color(0xFF22C55E)
val OverrideAmber = Color(0xFFF59E0B)
val SectorPurple = Color(0xFFA855F7)
val BroadcastWhite = Color(0xFFF8FAFC)
val MutedSlate = Color(0xFF8E9AAF)

// Compatibility aliases so existing references across modules stay crisp & unified
val CarbonBlack = CarbonObsidian
val ApexOrange = F1Crimson
val CyanAccent = TelemetryCyan
val MetallicSilver = MutedSlate
val PureWhite = BroadcastWhite
val TrackGrey = GraphiteSurface
val Panel = GraphiteSurface
val PanelElevated = GraphiteElevated
val Danger = Color(0xFFEF4444)
val GreenFlag = ErsElectricLime
val YellowFlag = OverrideAmber
val PitLane = Color(0xFF6366F1)

val CarbonGradient = Brush.verticalGradient(
    listOf(Color(0xFF0E131D), CarbonObsidian, Color(0xFF06080C)),
)

val StudioFloorGradient = Brush.verticalGradient(
    listOf(Color(0xFF141A26), Color(0xFF0B0E15), Color(0xFF07090E)),
)

private val PitWallColorScheme = darkColorScheme(
    primary = F1Crimson,
    onPrimary = BroadcastWhite,
    primaryContainer = Color(0xFF3E0A0A),
    onPrimaryContainer = Color(0xFFFFD6D4),
    secondary = TelemetryCyan,
    onSecondary = CarbonObsidian,
    secondaryContainer = Color(0xFF062C38),
    onSecondaryContainer = Color(0xFFC2F5FF),
    tertiary = ErsElectricLime,
    background = CarbonObsidian,
    onBackground = BroadcastWhite,
    surface = GraphiteSurface,
    onSurface = BroadcastWhite,
    surfaceVariant = GraphiteSurface,
    onSurfaceVariant = MutedSlate,
    surfaceContainer = GraphiteSurface,
    surfaceContainerHigh = GraphiteElevated,
    surfaceContainerHighest = GraphiteHighest,
    surfaceContainerLow = Color(0xFF0C1018),
    outline = HairlineBorder,
    outlineVariant = HairlineSubtle,
    error = Danger,
    inversePrimary = Color(0xFFFF6B63),
)

private val PitWallTypography = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Black, fontSize = 40.sp, letterSpacing = (-1.2).sp),
    displayMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, letterSpacing = (-0.8).sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 26.sp, letterSpacing = (-0.4).sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 21.sp, letterSpacing = (-0.2).sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 18.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    titleSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, letterSpacing = 0.4.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 0.8.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 1.0.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, letterSpacing = 0.6.sp, fontFeatureSettings = "tnum"),
)

val TimingStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Bold,
    fontSize = 13.sp,
    color = BroadcastWhite,
    letterSpacing = (-0.2).sp,
    fontFeatureSettings = "tnum",
)

val TimingDense = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Medium,
    fontSize = 11.sp,
    color = MutedSlate,
    fontFeatureSettings = "tnum",
)

val TelemetryHeroStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Bold,
    fontSize = 20.sp,
    color = BroadcastWhite,
    letterSpacing = (-0.4).sp,
    fontFeatureSettings = "tnum",
)

val ApexShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

val CardRadius = 16.dp
val Grid = 4.dp
val CardShape = RoundedCornerShape(16.dp)
val PillShape = RoundedCornerShape(999.dp)
val RowHeight = 52.dp

data class MotionSettings(val reduceMotion: Boolean = false) {
    fun <T> fast() = if (reduceMotion) tween<T>(0) else tween<T>(220)
    fun <T> springy() = if (reduceMotion) tween<T>(0) else spring<T>(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.84f)
}

val LocalMotion = staticCompositionLocalOf { MotionSettings() }
val LocalTeamPrimary = staticCompositionLocalOf { F1Crimson }

@Composable
fun ApexTheme(
    reduceMotion: Boolean = false,
    teamPrimary: Color = F1Crimson,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalMotion provides MotionSettings(reduceMotion),
        LocalTeamPrimary provides teamPrimary,
    ) {
        MaterialTheme(
            colorScheme = PitWallColorScheme.copy(
                primary = teamPrimary,
                inversePrimary = teamPrimary.copy(alpha = 0.85f),
            ),
            typography = PitWallTypography,
            shapes = ApexShapes,
            content = content,
        )
    }
}
