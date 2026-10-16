package com.apex.gpm26.sim

import com.apex.gpm26.model.PitOutcome
import kotlin.random.Random

/**
 * Spec §7: nominal 2.30 s stationary, 92% clean, 6% minor delay, 2% critical.
 * Pit crew facility and team pit rating shrink variance.
 */
object PitStopModel {
    const val NOMINAL = 2.30

    fun roll(pitRating: Int, pitCrewLevel: Int, rng: Random): Pair<PitOutcome, Double> {
        val skill = ((pitRating - 80) + (pitCrewLevel - 3) * 3).coerceIn(-20, 20)
        val r = rng.nextDouble() * 100.0
        val cleanCut = 92.0 + skill * 0.15
        val minorCut = cleanCut + 6.0 - skill * 0.08
        return when {
            r <= cleanCut -> PitOutcome.CLEAN to (NOMINAL + rng.nextDouble() * 0.12 - 0.04)
            r <= minorCut -> PitOutcome.MINOR_DELAY to (NOMINAL + 0.40 + rng.nextDouble() * 0.80)
            else -> PitOutcome.CRITICAL to (NOMINAL + 2.0 + rng.nextDouble() * 6.0)
        }
    }

    fun totalLoss(circuitPitLossSeconds: Double, stationary: Double): Double =
        circuitPitLossSeconds + stationary
}
