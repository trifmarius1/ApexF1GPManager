package com.apex.gpm26.sim

import com.apex.gpm26.model.CarSetup
import com.apex.gpm26.model.Circuit
import com.apex.gpm26.model.DriverState
import com.apex.gpm26.model.EngineMode
import com.apex.gpm26.model.PowerUnitState
import com.apex.gpm26.model.QualiLap
import com.apex.gpm26.model.QualiState
import com.apex.gpm26.model.TeamState
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.model.WeatherSnapshot
import kotlin.random.Random

data class QualiEntrant(
    val driver: DriverState,
    val team: TeamState,
    val pu: PowerUnitState,
    val setup: CarSetup,
)

/**
 * Q1/Q2/Q3 progressive elimination. 22 cars → drop 5 → drop 5 → top 12.
 */
object QualifyingEngine {

    fun runSession(
        sessionIndex: Int,
        circuit: Circuit,
        weather: WeatherSnapshot,
        field: List<QualiEntrant>,
        alreadyOut: Set<String>,
        trackEvolution: Double,
        rng: Random,
    ): List<QualiLap> {
        val compound = if (weather.waterLevel >= DynamicWeatherSystem.SLICK_MAX) {
            DynamicWeatherSystem.optimalCompound(weather.waterLevel, circuit.availableCompounds)
        } else {
            circuit.availableCompounds.filter { it.isDry }.maxBy { it.grip }
        }
        val push = sessionIndex >= 2
        return field.filter { it.driver.id !in alreadyOut }.map { e ->
            QualiLap(
                driverId = e.driver.id,
                time = flyingLap(e, circuit, weather, compound, trackEvolution, push, rng),
                compound = compound,
                valid = true,
            )
        }.sortedBy { it.time }
    }

    fun applyEliminations(state: QualiState, session: Int, fieldSize: Int = 22): QualiState {
        val drop = 5
        return when (session) {
            1 -> {
                val sorted = state.q1.sortedBy { it.time }
                val out = sorted.takeLast(drop).map { it.driverId }
                state.copy(eliminatedQ1 = out, session = com.apex.gpm26.model.SessionType.Q2)
            }
            2 -> {
                val sorted = state.q2.sortedBy { it.time }
                val out = sorted.takeLast(drop).map { it.driverId }
                state.copy(eliminatedQ2 = out, session = com.apex.gpm26.model.SessionType.Q3)
            }
            else -> {
                val grid = buildGrid(state, fieldSize)
                state.copy(grid = grid, session = com.apex.gpm26.model.SessionType.RACE)
            }
        }
    }

    fun buildGrid(state: QualiState, fieldSize: Int = 22): List<String> {
        val q3 = state.q3.sortedBy { it.time }.map { it.driverId }
        val q2out = state.q2.sortedBy { it.time }.map { it.driverId }.filter { it in state.eliminatedQ2 }
        val q1out = state.q1.sortedBy { it.time }.map { it.driverId }.filter { it in state.eliminatedQ1 }
        val q2rest = state.q2.sortedBy { it.time }.map { it.driverId }
            .filter { it !in q3 && it !in q2out && it !in q1out }
        return (q3 + q2rest + q2out + q1out).distinct().take(fieldSize)
    }

    fun applyGridPenalties(grid: List<String>, penalties: Map<String, Int>): List<String> {
        val slots = grid.toMutableList()
        val movers = penalties.entries.filter { it.value > 0 }.sortedByDescending { it.value }
        for ((id, places) in movers) {
            val from = slots.indexOf(id)
            if (from < 0) continue
            slots.removeAt(from)
            val to = (from + places).coerceAtMost(slots.size)
            slots.add(to, id)
        }
        return slots
    }

    internal fun flyingLap(
        e: QualiEntrant,
        circuit: Circuit,
        weather: WeatherSnapshot,
        compound: TyreCompound,
        evolution: Double,
        push: Boolean,
        rng: Random,
    ): Double {
        val wet = (weather.waterLevel / 3.0).coerceIn(0.0, 1.0)
        val skill = (e.driver.pace * (1 - wet) + e.driver.wet * wet) / 100.0
        val car = (e.team.aero + e.team.chassis + e.team.powerUnit) / 300.0
        val rd = 1.0 + (e.team.rd.aeroLevel + e.team.rd.chassisLevel + e.team.rd.powertrainLevel) * 0.0015
        val pu = PowerUnitModel.powerMultiplier(e.pu.minHealth, if (push) EngineMode.QUALY_OVERRIDE else EngineMode.ATTACK)
        val grip = TyreDegradationModel.gripFactor(compound, 96.0, weather.waterLevel, compound.optimalTemp, 1.2)
        val setup = e.setup.scoreFor(circuit) * 1.4
        val traffic = rng.nextDouble() * 0.18
        val nerve = (1.0 - e.driver.experience / 100.0) * (rng.nextDouble() - 0.5) * 0.45
        val form = -e.driver.form * 0.03
        val base = circuit.refLapSeconds * 0.965
        val performance = (skill * 0.6 + car * 0.4) * rd
        return (base * (1.06 - performance * 0.15) / (0.7 + 0.3 * pu) / (0.7 + 0.3 * grip)
            + setup + traffic + nerve + form - evolution * 0.25)
            .coerceAtLeast(circuit.refLapSeconds * 0.86)
    }
}
