package com.apex.gpm26.visual

import com.apex.gpm26.model.AeroMode
import com.apex.gpm26.model.EngineMode
import com.apex.gpm26.model.LiveCarSnapshot
import com.apex.gpm26.model.TyreCompound

/**
 * Authoritative 2026 FIA Formula 1 Technical Regulations visual & geometry model.
 *
 * Captures the defining visual changes of the 2026 era:
 * - Shorter & narrower nimble chassis: 3400 mm max wheelbase, 1900 mm width, 768 kg min weight.
 * - Active Aerodynamics: movable front & rear wing flaps switching between
 *   [AeroMode.Z_MODE] (cornering high-downforce) and [AeroMode.X_MODE] (straight-line low-drag).
 * - Simplified 2-element rear wing with NO lower beam wing.
 * - Narrower 1600 mm front wing with curved inboard endplates & footplates.
 * - Flat simplified floor with in-washing floor fences (no bulky 2022-2025 outwash tunnels).
 * - Narrower 18-inch Pirelli tyres (280 mm front / 375 mm rear) with compound sidewall rings.
 * - 50/50 hybrid Power Unit with 350 kW MGU-K & Manual Override Mode (MOM).
 */
object F1Car2026Spec {
    const val WHEELBASE_MM: Int = 3400
    const val OVERALL_WIDTH_MM: Int = 1900
    const val FRONT_WING_SPAN_MM: Int = 1600
    const val REAR_WING_SPAN_MM: Int = 1000
    const val MIN_WEIGHT_KG: Int = 768
    const val MGU_K_POWER_KW: Int = 350
    const val FRONT_TYRE_WIDTH_MM: Int = 280
    const val REAR_TYRE_WIDTH_MM: Int = 375
    const val RIM_DIAMETER_INCHES: Int = 18
    const val HAS_LOWER_BEAM_WING: Boolean = false

    /** Aspect ratio width / length for top-down rendering (1900 / 5120 ≈ 0.371). */
    const val TOP_DOWN_ASPECT: Float = 0.375f

    /** Aspect ratio height / length for side studio rendering. */
    const val SIDE_ASPECT: Float = 0.32f

    /**
     * Normalized active-aero flap opening factor (0f = Z-Mode closed high downforce,
     * 1f = X-Mode open low-drag straight-line slot).
     */
    fun flapOpening(mode: AeroMode): Float = when (mode) {
        AeroMode.Z_MODE -> 0.0f
        AeroMode.X_MODE -> 1.0f
    }

    /** Rear wing upper flap pitch in degrees (lower = flatter/open in X-Mode). */
    fun rearFlapAngleDeg(mode: AeroMode): Float = when (mode) {
        AeroMode.Z_MODE -> 32f
        AeroMode.X_MODE -> 6f
    }

    /** Front wing upper flap pitch in degrees. */
    fun frontFlapAngleDeg(mode: AeroMode): Float = when (mode) {
        AeroMode.Z_MODE -> 26f
        AeroMode.X_MODE -> 8f
    }

    /** T-cam broadcast colour: Driver 1 = Carbon Black, Driver 2 = Fluo Yellow. */
    fun tCamArgb(isSecondDriver: Boolean): Int =
        if (isSecondDriver) 0xFFEAFF00.toInt() else 0xFF14171F.toInt()

    /** Short Pirelli broadcast badge letter (H / M / S / I / W). */
    fun pirelliLetter(compound: TyreCompound): String = when (compound) {
        TyreCompound.C1, TyreCompound.C2 -> "H"
        TyreCompound.C3, TyreCompound.C4 -> "M"
        TyreCompound.C5, TyreCompound.C6 -> "S"
        TyreCompound.INTERMEDIATE -> "I"
        TyreCompound.WET -> "W"
    }

    /** Human-readable 2026 spec readout for Garage & Car Studio HUD. */
    val techSpecChips: List<Pair<String, String>> = listOf(
        "WHEELBASE" to "${WHEELBASE_MM} mm",
        "WIDTH" to "${OVERALL_WIDTH_MM} mm",
        "MGU-K" to "${MGU_K_POWER_KW} kW",
        "WEIGHT" to "${MIN_WEIGHT_KG} kg",
        "REAR WING" to "2-EL ACTIVE",
        "WHEELS" to "${RIM_DIAMETER_INCHES}\" PIRELLI",
    )
}

/**
 * Immutable visual state driving both the Studio Showcase and Track Map 2026 F1 car renderers.
 */
data class F1Car2026VisualState(
    val primaryHex: String,
    val secondaryHex: String,
    val accentHex: String,
    val driverNumber: Int = 1,
    val isSecondDriver: Boolean = false,
    val tyre: TyreCompound = TyreCompound.C5,
    val aeroMode: AeroMode = AeroMode.Z_MODE,
    val overrideActive: Boolean = false,
    val harvesting: Boolean = false,
    val brakingIntensity: Float = 0.0f,
    val batteryPct: Float = 0.78f,
    val rainLightOn: Boolean = false,
) {
    companion object {
        fun fromLiveCar(
            car: LiveCarSnapshot,
            isSecondDriver: Boolean = false,
            isWet: Boolean = false,
        ): F1Car2026VisualState = F1Car2026VisualState(
            primaryHex = car.primary,
            secondaryHex = car.secondary,
            accentHex = car.accent,
            driverNumber = car.number,
            isSecondDriver = isSecondDriver,
            tyre = car.tyre,
            aeroMode = car.aeroMode,
            overrideActive = car.momActive || car.engineMode == EngineMode.QUALY_OVERRIDE,
            harvesting = car.engineMode == EngineMode.LIFT_AND_COAST,
            brakingIntensity = if (car.aeroMode == AeroMode.Z_MODE) 0.45f else 0.0f,
            batteryPct = (car.battery / 100.0).toFloat().coerceIn(0f, 1f),
            rainLightOn = isWet || car.engineMode == EngineMode.LIFT_AND_COAST,
        )
    }
}
