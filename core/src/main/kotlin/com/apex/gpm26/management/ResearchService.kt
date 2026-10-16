package com.apex.gpm26.management

import com.apex.gpm26.model.CareerState
import com.apex.gpm26.model.RdDepartment
import com.apex.gpm26.model.RdState
import com.apex.gpm26.model.TeamState
import kotlin.math.pow

object ResearchService {
    const val MAX_LEVEL = 20

    fun upgradeCost(level: Int): Long =
        (1_200_000.0 * 1.16.pow((level - 1).coerceAtLeast(0))).toLong()

    fun weeksRequired(level: Int): Double = 1.0 + level / 4.0

    fun setFocus(team: TeamState, dept: RdDepartment): TeamState =
        team.copy(rd = team.rd.copy(focus = dept))

    fun tryStartUpgrade(team: TeamState, dept: RdDepartment): Pair<TeamState, String> {
        val level = levelOf(team.rd, dept)
        if (level >= MAX_LEVEL) return team to "Department already at the cap."
        val cost = upgradeCost(level)
        if (team.budget < cost) return team to "Insufficient budget (${format(cost)} required)."
        val spent = team.copy(budget = team.budget - cost, rd = team.rd.copy(focus = dept))
        return spent to "Allocated ${format(cost)} to ${dept.name.lowercase()}."
    }

    fun tickRound(career: CareerState): CareerState {
        var next = career
        for (team in career.teams) {
            val tunnel = 1.0 + team.facilities.windTunnel * 0.08
            val hq = 1.0 + team.hqLevel * 0.03
            val progress = (1.0 * tunnel * hq)
            var rd = team.rd
            rd = addProgress(rd, rd.focus, progress)
            val (rd2, aeroGain) = maybeLevel(rd, RdDepartment.AERODYNAMICS)
            val (rd3, chaGain) = maybeLevel(rd2, RdDepartment.CHASSIS)
            val (rd4, puGain) = maybeLevel(rd3, RdDepartment.POWERTRAIN)
            val (rd5, durGain) = maybeLevel(rd4, RdDepartment.DURABILITY)
            var updated = team.copy(
                rd = rd5,
                aero = (team.aero + aeroGain).coerceAtMost(99),
                chassis = (team.chassis + chaGain).coerceAtMost(99),
                powerUnit = (team.powerUnit + puGain).coerceAtMost(99),
            )
            if (durGain > 0) {
                // durability feeds wear resistance via rd.durabilityLevel already
            }
            next = next.replaceTeam(updated)
        }
        return next
    }

    fun effectsSummary(rd: RdState): String =
        "Aero L${rd.aeroLevel} · Chassis L${rd.chassisLevel} · PU L${rd.powertrainLevel} · Durability L${rd.durabilityLevel}"

    private fun addProgress(rd: RdState, dept: RdDepartment, amount: Double): RdState {
        val need = weeksRequired(levelOf(rd, dept))
        val add = amount / need
        return when (dept) {
            RdDepartment.AERODYNAMICS -> rd.copy(aeroProgress = rd.aeroProgress + add)
            RdDepartment.CHASSIS -> rd.copy(chassisProgress = rd.chassisProgress + add)
            RdDepartment.POWERTRAIN -> rd.copy(powertrainProgress = rd.powertrainProgress + add)
            RdDepartment.DURABILITY -> rd.copy(durabilityProgress = rd.durabilityProgress + add)
        }
    }

    private fun maybeLevel(rd: RdState, dept: RdDepartment): Pair<RdState, Int> {
        fun bump(level: Int, progress: Double, setter: (Int, Double) -> RdState): Pair<RdState, Int> {
            if (level >= MAX_LEVEL || progress < 1.0) return rd to 0
            return setter(level + 1, progress - 1.0) to 1
        }
        return when (dept) {
            RdDepartment.AERODYNAMICS -> bump(rd.aeroLevel, rd.aeroProgress) { l, p -> rd.copy(aeroLevel = l, aeroProgress = p) }
            RdDepartment.CHASSIS -> bump(rd.chassisLevel, rd.chassisProgress) { l, p -> rd.copy(chassisLevel = l, chassisProgress = p) }
            RdDepartment.POWERTRAIN -> bump(rd.powertrainLevel, rd.powertrainProgress) { l, p -> rd.copy(powertrainLevel = l, powertrainProgress = p) }
            RdDepartment.DURABILITY -> bump(rd.durabilityLevel, rd.durabilityProgress) { l, p -> rd.copy(durabilityLevel = l, durabilityProgress = p) }
        }
    }

    private fun levelOf(rd: RdState, dept: RdDepartment): Int = when (dept) {
        RdDepartment.AERODYNAMICS -> rd.aeroLevel
        RdDepartment.CHASSIS -> rd.chassisLevel
        RdDepartment.POWERTRAIN -> rd.powertrainLevel
        RdDepartment.DURABILITY -> rd.durabilityLevel
    }

    private fun format(v: Long): String = "€${v / 1_000_000}M"
}
