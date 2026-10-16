package com.apex.gpm26.sim

import com.apex.gpm26.model.EngineMode
import com.apex.gpm26.model.PowerUnitState
import kotlin.math.pow

/**
 * 2026-style hybrid: 1.6L V6 535 bhp + MGU-K 350 kW. Spec §5.
 *
 * Health < 65% → power loss. Health < 40% → rising DNF probability.
 * Allocation: 3 ICE, 3 Turbo, 3 MGU-K, 2 Energy Store.
 * Exceeding allocation → +10 then +5 grid places.
 *
 * Extra (research-backed, original implementation): MGU-K rampdown above
 * high speed so X-mode + full deploy cannot run away on long straights.
 */
object PowerUnitModel {
    const val ICE_BHP = 535.0
    const val MGUK_KW = 350.0
    const val MGUK_BHP = 470.0
    const val TOTAL_BHP = 1005.0
    const val ES_DELTA_MJ = 4.0
    const val HARVEST_CAP_MJ = 9.0
    const val RAMPDOWN_START_KMH = 290.0
    const val RAMPDOWN_END_KMH = 355.0

    const val ICE_ALLOC = 3
    const val TURBO_ALLOC = 3
    const val MGUK_ALLOC = 3
    const val ES_ALLOC = 2

    fun powerMultiplier(health: Double, mode: EngineMode): Double {
        val wearLoss = if (health < 65.0) ((65.0 - health) / 65.0) * 0.08 else 0.0
        return (mode.power * (1.0 - wearLoss)).coerceAtLeast(0.55)
    }

    fun dnfProbabilityPerLap(health: Double): Double {
        if (health >= 40.0) return 0.0
        return ((40.0 - health) / 40.0).pow(2.0) * 0.08
    }

    fun batteryAfterLap(battery: Double, mode: EngineMode, regenBoost: Double): Double {
        val delta = mode.batteryPerLap + regenBoost
        return (battery + delta).coerceIn(0.0, 100.0)
    }

    fun canUseMom(battery: Double, gapSeconds: Double): Boolean =
        battery > 20.0 && gapSeconds <= 1.0

    fun momBoost(): Double = 0.35

    fun rampdownFactor(speedKmh: Double): Double {
        if (speedKmh <= RAMPDOWN_START_KMH) return 1.0
        if (speedKmh >= RAMPDOWN_END_KMH) return 0.0
        return 1.0 - (speedKmh - RAMPDOWN_START_KMH) / (RAMPDOWN_END_KMH - RAMPDOWN_START_KMH)
    }

    fun takeNewComponent(pu: PowerUnitState, component: String): PowerUnitState {
        val next = when (component) {
            "ICE" -> pu.copy(iceCount = pu.iceCount + 1, iceHealth = 100.0)
            "TURBO" -> pu.copy(turboCount = pu.turboCount + 1, turboHealth = 100.0)
            "MGUK" -> pu.copy(mguKCount = pu.mguKCount + 1, mguKHealth = 100.0)
            "ES" -> pu.copy(esCount = pu.esCount + 1, esHealth = 100.0)
            else -> pu
        }
        return next.copy(pendingGridPenalty = next.pendingGridPenalty + extraPenalty(next, pu))
    }

    fun extraPenalty(after: PowerUnitState, before: PowerUnitState): Int {
        var p = 0
        fun bump(count: Int, alloc: Int, increased: Boolean) {
            if (!increased || count <= alloc) return
            p += if (count == alloc + 1) 10 else 5
        }
        bump(after.iceCount, ICE_ALLOC, after.iceCount > before.iceCount)
        bump(after.turboCount, TURBO_ALLOC, after.turboCount > before.turboCount)
        bump(after.mguKCount, MGUK_ALLOC, after.mguKCount > before.mguKCount)
        bump(after.esCount, ES_ALLOC, after.esCount > before.esCount)
        return p
    }

    fun consumeGridPenalty(pu: PowerUnitState): Pair<Int, PowerUnitState> =
        pu.pendingGridPenalty to pu.copy(pendingGridPenalty = 0)
}
