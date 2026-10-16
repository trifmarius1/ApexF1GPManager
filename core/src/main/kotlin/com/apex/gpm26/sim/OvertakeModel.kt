package com.apex.gpm26.sim

import com.apex.gpm26.model.AeroMode
import com.apex.gpm26.model.Circuit
import kotlin.math.exp
import kotlin.random.Random

/**
 * Logistic overtake (spec §7) using track difficulty, aero boost and MOM boost.
 */
object OvertakeModel {
    fun probability(
        paceDeltaSeconds: Double,
        circuit: Circuit,
        attackerAero: AeroMode,
        defenderAero: AeroMode,
        mom: Boolean,
        wetness: Double,
        streetPenalty: Double,
    ): Double {
        val difficulty = 0.25 + circuit.overtakeDifficulty * 0.28
        val aeroBoost = when {
            attackerAero == AeroMode.X_MODE && defenderAero == AeroMode.Z_MODE -> 0.22
            attackerAero == AeroMode.X_MODE -> 0.10
            else -> 0.0
        }
        val momBoost = if (mom) PowerUnitModel.momBoost() else 0.0
        val wet = wetness * 0.12
        val z = 3.1 * (paceDeltaSeconds + aeroBoost + momBoost + wet - difficulty - streetPenalty)
        return (1.0 / (1.0 + exp(-z))).coerceIn(0.01, 0.92)
    }

    fun attempt(
        paceDeltaSeconds: Double,
        circuit: Circuit,
        attackerAero: AeroMode,
        defenderAero: AeroMode,
        mom: Boolean,
        waterLevel: Double,
        rng: Random,
    ): Boolean {
        val street = if (circuit.isStreet) 0.18 else 0.0
        val p = probability(paceDeltaSeconds, circuit, attackerAero, defenderAero, mom, waterLevel / 3.0, street)
        return rng.nextDouble() < p
    }
}
