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

val CarbonBlack = Color(0xFF0A0A0B)
val ApexOrange = Color(0xFFFF6B00)
val CyanAccent = Color(0xFF00D4FF)
val MetallicSilver = Color(0xFFC0C0C0)
val PureWhite = Color(0xFFFFFFFF)
val TrackGrey = Color(0xFF1C1C1E)
val Panel = Color(0xFF141418)
val PanelElevated = Color(0xFF1E1E24)
val Danger = Color(0xFFFF3B30)
val GreenFlag = Color(0xFF34C759)
val YellowFlag = Color(0xFFFFD60A)
val PitLane = Color(0xFF5E5CE6)

val CarbonGradient = Brush.verticalGradient(
    listOf(Color(0xFF101014), CarbonBlack, Color(0xFF070708)),
)

private val Colors = darkColorScheme(
    primary = ApexOrange,
    onPrimary = CarbonBlack,
    primaryContainer = Color(0xFF3D1C00),
    onPrimaryContainer = Color(0xFFFFDBBE),
    secondary = CyanAccent,
    onSecondary = CarbonBlack,
    secondaryContainer = Color(0xFF003844),
    onSecondaryContainer = Color(0xFFB8F3FF),
    tertiary = MetallicSilver,
    background = CarbonBlack,
    onBackground = PureWhite,
    surface = TrackGrey,
    onSurface = PureWhite,
    surfaceVariant = Panel,
    onSurfaceVariant = MetallicSilver,
    surfaceContainer = Panel,
    surfaceContainerHigh = PanelElevated,
    surfaceContainerHighest = Color(0xFF26262E),
    surfaceContainerLow = Color(0xFF101014),
    outline = Color(0xFF3A3A44),
    outlineVariant = Color(0xFF2A2A32),
    error = Danger,
    inversePrimary = Color(0xFFFFB080),
)

private val Type = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 42.sp, letterSpacing = (-1).sp),
    displayMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 34.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 28.sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
    headlineSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, letterSpacing = 0.2.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 14.sp, letterSpacing = 0.4.sp),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, letterSpacing = 0.6.sp),
    labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.8.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.4.sp),
)

val TimingStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.SemiBold,
    fontSize = 13.sp,
    color = PureWhite,
    letterSpacing = (-0.2).sp,
)

val TimingDense = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Medium,
    fontSize = 11.sp,
    color = MetallicSilver,
)

val ApexShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

val CardRadius = 20.dp
val Grid = 4.dp
val CardShape = RoundedCornerShape(20.dp)
val PillShape = RoundedCornerShape(28.dp)
val RowHeight = 52.dp

data class MotionSettings(val reduceMotion: Boolean = false) {
    fun <T> fast() = if (reduceMotion) tween<T>(0) else tween<T>(240)
    fun <T> springy() = if (reduceMotion) tween<T>(0) else spring<T>(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.82f)
}

val LocalMotion = staticCompositionLocalOf { MotionSettings() }
val LocalTeamPrimary = staticCompositionLocalOf { ApexOrange }

@Composable
fun ApexTheme(
    reduceMotion: Boolean = false,
    teamPrimary: Color = ApexOrange,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalMotion provides MotionSettings(reduceMotion),
        LocalTeamPrimary provides teamPrimary,
    ) {
        MaterialTheme(
            colorScheme = Colors.copy(primary = teamPrimary, inversePrimary = teamPrimary.copy(alpha = 0.85f)),
            typography = Type,
            shapes = ApexShapes,
            content = content,
        )
    }
}
