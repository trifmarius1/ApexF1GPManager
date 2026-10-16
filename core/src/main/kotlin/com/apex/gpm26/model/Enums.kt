package com.apex.gpm26.model

import kotlinx.serialization.Serializable

@Serializable
enum class EngineMode(
    val label: String,
    val power: Double,
    val batteryPerLap: Double,
    val fuelFlow: Double,
    val iceWear: Double,
) {
    LIFT_AND_COAST("Lift & Coast", 0.82, 18.0, -0.15, 0.5),
    BALANCED("Balanced", 1.00, 0.0, 0.0, 1.0),
    ATTACK("Attack", 1.06, -12.0, 0.08, 1.8),
    QUALY_OVERRIDE("Qualy Override", 1.14, -35.0, 0.22, 3.5),
}

@Serializable
enum class AeroMode { Z_MODE, X_MODE }

@Serializable
enum class TyreCompound(
    val code: String,
    val label: String,
    val isDry: Boolean,
    val grip: Double,
    val baseWear: Double,
    val cliff: Double,
    val warmUpLaps: Double,
    val optimalTemp: Double,
) {
    C1("C1", "Hard", true, 0.96, 1.35, 18.0, 2.2, 88.0),
    C2("C2", "Med-Hard", true, 0.98, 1.70, 22.0, 1.8, 91.0),
    C3("C3", "Medium", true, 1.00, 2.15, 26.0, 1.4, 94.0),
    C4("C4", "Med-Soft", true, 1.025, 2.80, 30.0, 1.1, 97.0),
    C5("C5", "Soft", true, 1.05, 3.55, 34.0, 0.8, 100.0),
    C6("C6", "SuperSoft", true, 1.075, 4.40, 38.0, 0.5, 103.0),
    INTERMEDIATE("I", "Intermediate", false, 0.88, 2.40, 20.0, 0.6, 70.0),
    WET("W", "Full Wet", false, 0.78, 1.85, 16.0, 0.4, 55.0),
    ;

    companion object {
        fun dryRange(from: Int, to: Int): List<TyreCompound> {
            val all = listOf(C1, C2, C3, C4, C5, C6)
            return all.filter { it.ordinal + 1 in from..to }
        }

        fun fromCode(code: String): TyreCompound? =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) || it.name.equals(code, ignoreCase = true) }
    }
}

@Serializable
enum class SessionType { FP1, FP2, FP3, Q1, Q2, Q3, RACE }

@Serializable
enum class WeekendPhase {
    PADDOCK,
    FP1, FP2, FP3,
    Q1, Q2, Q3,
    RACE,
    PODIUM,
    DEBRIEF,
    COMPLETE,
}

@Serializable
enum class AiPersonality { AGGRESSIVE, CONSERVATIVE, OPPORTUNISTIC, TECHNICAL }

@Serializable
enum class AiGoal { TITLE_CHALLENGE, MIDFIELD, SURVIVAL }

@Serializable
enum class FacilityType { HQ, PIT_CREW, WIND_TUNNEL, SIMULATOR }

@Serializable
enum class RdDepartment { AERODYNAMICS, CHASSIS, POWERTRAIN, DURABILITY }

@Serializable
enum class FlagState { GREEN, VSC, SAFETY_CAR, RED }

@Serializable
enum class CarStatus { RUNNING, PITTING, OUT_LAP, IN_LAP, DNF, DSQ, FINISHED }

@Serializable
enum class DnfCause {
    NONE, POWER_UNIT, GEARBOX, COLLISION, SPIN, SUSPENSION, HYDRAULICS, DRIVER_ERROR
}

@Serializable
enum class PitOutcome { CLEAN, MINOR_DELAY, CRITICAL }

@Serializable
data class TrackPoint(val x: Float, val y: Float)
