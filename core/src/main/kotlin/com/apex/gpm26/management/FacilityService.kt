package com.apex.gpm26.management

import com.apex.gpm26.model.FacilityType
import com.apex.gpm26.model.TeamState
import kotlin.math.pow

object FacilityService {
    fun maxLevel(type: FacilityType): Int = when (type) {
        FacilityType.HQ -> 5
        else -> 10
    }

    fun cost(type: FacilityType, current: Int): Long {
        val base = when (type) {
            FacilityType.HQ -> 8_000_000.0
            FacilityType.PIT_CREW -> 2_400_000.0
            FacilityType.WIND_TUNNEL -> 3_600_000.0
            FacilityType.SIMULATOR -> 2_800_000.0
        }
        return (base * 1.22.pow(current)).toLong()
    }

    fun upgrade(team: TeamState, type: FacilityType): Pair<TeamState, String> {
        val current = level(team, type)
        if (current >= maxLevel(type)) return team to "Already at maximum level."
        val price = cost(type, current)
        if (team.budget < price) return team to "Need ${price / 1_000_000}M."
        val next = when (type) {
            FacilityType.HQ -> team.copy(
                budget = team.budget - price,
                hqLevel = current + 1,
                facilities = team.facilities.copy(hq = current + 1),
            )
            FacilityType.PIT_CREW -> team.copy(
                budget = team.budget - price,
                facilities = team.facilities.copy(pitCrew = current + 1),
                pit = (team.pit + 1).coerceAtMost(99),
            )
            FacilityType.WIND_TUNNEL -> team.copy(
                budget = team.budget - price,
                facilities = team.facilities.copy(windTunnel = current + 1),
            )
            FacilityType.SIMULATOR -> team.copy(
                budget = team.budget - price,
                facilities = team.facilities.copy(simulator = current + 1),
            )
        }
        return next to "Upgraded ${type.name.lowercase().replace('_', ' ')} to level ${current + 1}."
    }

    fun level(team: TeamState, type: FacilityType): Int = when (type) {
        FacilityType.HQ -> team.hqLevel
        FacilityType.PIT_CREW -> team.facilities.pitCrew
        FacilityType.WIND_TUNNEL -> team.facilities.windTunnel
        FacilityType.SIMULATOR -> team.facilities.simulator
    }
}
