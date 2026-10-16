package com.apex.gpm26.sim

import com.apex.gpm26.model.CarSetup
import com.apex.gpm26.model.Circuit
import com.apex.gpm26.model.PracticeState
import com.apex.gpm26.model.TeamState
import com.apex.gpm26.model.WeatherSnapshot
import kotlin.random.Random

enum class PracticeFocus { AERO, TYRES, RACE_PACE, QUALI_SIM }

object PracticeEngine {

    fun run(
        session: Int,
        circuit: Circuit,
        weather: WeatherSnapshot,
        team: TeamState,
        setup: CarSetup,
        practice: PracticeState,
        focus: PracticeFocus,
        rng: Random,
    ): Pair<CarSetup, PracticeState> {
        val simBoost = team.facilities.simulator * 0.012
        val tunnel = team.facilities.windTunnel * 0.01
        val discovery = (0.10 + simBoost + tunnel + rng.nextDouble() * 0.06).coerceAtMost(0.28)
        val newSetup = when (focus) {
            PracticeFocus.AERO -> {
                val target = if (circuit.isStreet) 72 else 38 + circuit.grip * 4
                setup.copy(
                    wing = blend(setup.wing, target, 0.45),
                    discovered = (setup.discovered + discovery).coerceAtMost(1.0),
                )
            }
            PracticeFocus.TYRES -> setup.copy(discovered = (setup.discovered + discovery * 0.7).coerceAtMost(1.0))
            PracticeFocus.RACE_PACE -> setup.copy(
                brakeBalance = blend(setup.brakeBalance, 54, 0.3),
                diff = blend(setup.diff, if (circuit.isStreet) 58 else 46, 0.3),
                discovered = (setup.discovered + discovery * 0.8).coerceAtMost(1.0),
            )
            PracticeFocus.QUALI_SIM -> setup.copy(
                wing = blend(setup.wing, if (circuit.isStreet) 68 else 42, 0.35),
                discovered = (setup.discovered + discovery * 0.9).coerceAtMost(1.0),
            )
        }
        val tyreKnow = practice.tyreKnowledge + when (focus) {
            PracticeFocus.TYRES -> 0.28
            else -> 0.10
        }
        val note = sessionNote(session, focus, weather, circuit)
        val updatedPractice = when (session) {
            1 -> practice.copy(fp1Complete = true, tyreKnowledge = tyreKnow.coerceAtMost(1.0), notes = practice.notes + note)
            2 -> practice.copy(fp2Complete = true, tyreKnowledge = tyreKnow.coerceAtMost(1.0), notes = practice.notes + note)
            else -> practice.copy(fp3Complete = true, tyreKnowledge = tyreKnow.coerceAtMost(1.0), notes = practice.notes + note)
        }
        return newSetup to updatedPractice
    }

    private fun blend(current: Int, target: Int, alpha: Double): Int =
        (current + (target - current) * alpha).toInt().coerceIn(20, 80)

    private fun sessionNote(session: Int, focus: PracticeFocus, weather: WeatherSnapshot, circuit: Circuit): String {
        val wx = when {
            weather.waterLevel > 2.4 -> "standing water"
            weather.waterLevel >= 0.8 -> "damp patches"
            else -> "dry rubbering-in"
        }
        return "FP$session · ${focus.name.lowercase().replace('_', ' ')} · $wx at ${circuit.shortName}"
    }
}
