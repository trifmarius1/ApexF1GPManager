package com.apex.gpm26.sim

import com.apex.gpm26.model.TyreCompound
import kotlin.math.pow

/**
 * Authoritative tyre model from Master Spec §6.
 *
 * WearPerLap = BaseWear * (1 + Abrasiveness/5) * (1 + (Aggression-50)/100) * ThermalModifier
 *
 * PaceLoss (seconds) =
 *   if health >= cliff: ((100-health)/100)^1.8 * 2.2
 *   else:               2.2 + ((cliff-health)/cliff)^3 * 6.5
 */
object TyreDegradationModel {

    fun wearPerLap(
        compound: TyreCompound,
        abrasiveness: Int,
        aggression: Int,
        thermalModifier: Double,
        waterLevel: Double,
        conditionMismatch: Double,
    ): Double {
        val base = compound.baseWear
        val abrasionTerm = 1.0 + abrasiveness / 5.0
        val aggressionTerm = 1.0 + (aggression - 50) / 100.0
        val wetWear = wetWearMultiplier(compound, waterLevel)
        val mismatch = 1.0 + conditionMismatch.coerceAtLeast(0.0)
        return (base * abrasionTerm * aggressionTerm * thermalModifier * wetWear * mismatch)
            .coerceAtLeast(0.05)
    }

    fun thermalModifier(compound: TyreCompound, tyreTemp: Double): Double {
        val delta = kotlin.math.abs(tyreTemp - compound.optimalTemp)
        return 1.0 + (delta / 40.0).pow(2.0)
    }

    /**
     * Condition mismatch 0..1+ : slicks in standing water, wets on dry, etc.
     */
    fun conditionMismatch(compound: TyreCompound, waterLevel: Double): Double {
        return when {
            compound.isDry && waterLevel > 2.4 -> 1.6 + (waterLevel - 2.4) * 0.35
            compound.isDry && waterLevel >= 0.8 -> 0.45 + (waterLevel - 0.8) * 0.4
            compound == TyreCompound.INTERMEDIATE && waterLevel < 0.35 -> 0.55
            compound == TyreCompound.INTERMEDIATE && waterLevel > 3.2 -> 0.50
            compound == TyreCompound.WET && waterLevel < 0.8 -> 0.90
            compound == TyreCompound.WET && waterLevel < 1.6 -> 0.35
            else -> 0.0
        }
    }

    fun paceLossSeconds(health: Double, cliff: Double): Double {
        val h = health.coerceIn(0.0, 100.0)
        return if (h >= cliff) {
            ((100.0 - h) / 100.0).pow(1.8) * 2.2
        } else {
            2.2 + ((cliff - h) / cliff).pow(3.0) * 6.5
        }
    }

    fun gripFactor(compound: TyreCompound, health: Double, waterLevel: Double, tyreTemp: Double, lapsOnTyre: Double): Double {
        val mismatch = conditionMismatch(compound, waterLevel)
        val thermal = thermalModifier(compound, tyreTemp)
        val warm = (lapsOnTyre / compound.warmUpLaps).coerceIn(0.55, 1.0)
        val cliffPenalty = if (health < compound.cliff) 0.82 else 1.0
        val wetGrip = when {
            compound.isDry && waterLevel > 2.4 -> 0.55
            compound.isDry && waterLevel >= 0.8 -> 0.78
            compound == TyreCompound.INTERMEDIATE && waterLevel in 0.8..2.4 -> 1.08
            compound == TyreCompound.WET && waterLevel > 2.4 -> 1.12
            else -> 1.0
        }
        return compound.grip * warm * cliffPenalty * wetGrip / (1.0 + mismatch * 0.55) / (0.85 + 0.15 * thermal)
    }

    fun updateTemp(
        compound: TyreCompound,
        current: Double,
        trackTemp: Double,
        aggression: Int,
        waterLevel: Double,
        dtLaps: Double,
    ): Double {
        val target = compound.optimalTemp * 0.35 + trackTemp * 1.15 + (aggression - 50) * 0.18
        val cooled = target - waterLevel * 6.0
        val rate = 0.35 * dtLaps
        return (current + (cooled - current) * rate).coerceIn(20.0, 140.0)
    }

    fun optimalDry(available: List<TyreCompound>, stintLaps: Int): TyreCompound {
        val dry = available.filter { it.isDry }.ifEmpty { listOf(TyreCompound.C3) }
        return dry.minBy { kotlin.math.abs(it.baseWear * stintLaps - 42.0) }
    }

    private fun wetWearMultiplier(compound: TyreCompound, waterLevel: Double): Double {
        return when (compound) {
            TyreCompound.INTERMEDIATE -> if (waterLevel in 0.8..2.4) 0.85 else 1.25
            TyreCompound.WET -> if (waterLevel > 2.4) 0.80 else 1.35
            else -> 1.0
        }
    }
}
