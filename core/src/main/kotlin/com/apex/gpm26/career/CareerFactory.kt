package com.apex.gpm26.career

import com.apex.gpm26.management.DriverMarket
import com.apex.gpm26.management.EconomyService
import com.apex.gpm26.model.CareerState
import com.apex.gpm26.model.FacilityMap
import com.apex.gpm26.model.PowerUnitState
import com.apex.gpm26.model.RdState
import com.apex.gpm26.model.RoundState
import com.apex.gpm26.model.TeamState
import com.apex.gpm26.seed.SeedData
import kotlin.random.Random

object CareerFactory {
    fun newCareer(playerTeamId: String, now: Long = System.currentTimeMillis(), seed: Int = 2026): CareerState {
        require(SeedData.teams.any { it.id == playerTeamId }) { "Unknown team $playerTeamId" }
        val rng = Random(seed)
        val teams = SeedData.teams.map { t ->
            val rdBase = ((t.aero + t.chassis + t.powerUnit) / 3 - 70).coerceIn(1, 12)
            val team = TeamState(
                id = t.id,
                name = t.name,
                country = t.country,
                primary = t.primary,
                secondary = t.secondary,
                accent = t.accent,
                budget = t.budget,
                hqLevel = t.hq,
                aero = t.aero,
                chassis = t.chassis,
                powerUnit = t.powerUnit,
                pit = t.pit,
                personality = t.personality,
                goal = t.goal,
                rd = RdState(
                    aeroLevel = rdBase,
                    chassisLevel = rdBase,
                    powertrainLevel = rdBase,
                    durabilityLevel = (rdBase - 1).coerceAtLeast(1),
                ),
                facilities = FacilityMap(
                    hq = t.hq,
                    pitCrew = (t.pit / 12).coerceIn(2, 8),
                    windTunnel = t.hq + 1,
                    simulator = t.hq,
                ),
            )
            EconomyService.seedSponsors(team, rng)
        }
        val drivers = SeedData.drivers.map { DriverMarket.toState(it, years = if (it.experience > 90) 2 else 3) }
        val pus = drivers.map { d ->
            PowerUnitState(
                id = "PU_${d.id}",
                teamId = d.teamId,
                driverId = d.id,
            )
        }
        val calendar = SeedData.circuits.map { RoundState(it.round, it.id) }
        val free = SeedData.freeAgents.map { DriverMarket.toState(it, years = 0).copy(teamId = "") }
        return CareerState(
            careerId = "CAREER_${now.toString(16)}",
            playerTeamId = playerTeamId,
            teams = teams,
            drivers = drivers,
            powerUnits = pus,
            calendar = calendar,
            freeAgents = free,
            createdAt = now,
            lastSavedAt = now,
        )
    }
}
