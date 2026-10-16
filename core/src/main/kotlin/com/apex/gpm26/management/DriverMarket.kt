package com.apex.gpm26.management

import com.apex.gpm26.model.CareerState
import com.apex.gpm26.model.DriverState
import com.apex.gpm26.model.MarketOffer
import com.apex.gpm26.model.NegotiationResult
import com.apex.gpm26.seed.SeedData
import kotlin.random.Random

object DriverMarket {

    fun expectedSalary(driver: DriverState): Long =
        (driver.value * 38 / 100).coerceAtLeast(1_800_000)

    fun negotiate(career: CareerState, offer: MarketOffer, rng: Random = Random.Default): Pair<CareerState, NegotiationResult> {
        val driver = (career.drivers + career.freeAgents).firstOrNull { it.id == offer.driverId }
            ?: return career to NegotiationResult(false, "Driver not found.")
        if (offer.years !in 1..3) {
            return career to NegotiationResult(false, "Contracts must be 1–3 years.")
        }
        val player = career.playerTeam()
        val expected = expectedSalary(driver)
        val yearsBonus = (3 - offer.years) * 0.06
        val moraleNeed = (70 - driver.morale) * 0.004
        val target = expected * (1.0 + yearsBonus + moraleNeed)
        val total = offer.salary + offer.signingBonus / offer.years
        if (player.budget < offer.salary / 24 + offer.signingBonus) {
            return career to NegotiationResult(false, "Payroll plus bonus exceeds available budget.")
        }
        val rivalHold = driver.teamId.isNotEmpty() && driver.teamId != career.playerTeamId && driver.contractYears > 1 && !driver.wantsOut
        val holdFactor = if (rivalHold) 1.18 else 1.0
        if (total + 1 < target * holdFactor * 0.92) {
            val counter = (target * holdFactor).toLong()
            return career to NegotiationResult(false, "${driver.name} wants more than that.", counter)
        }
        val roll = rng.nextDouble()
        val chance = ((total / (target * holdFactor)) - 0.85).coerceIn(0.15, 0.95)
        if (roll > chance) {
            return career to NegotiationResult(false, "${driver.name} is still considering other seats.", (target * 1.05).toLong())
        }
        val swapped = swapSeat(career, driver.copy(salary = offer.salary, contractYears = offer.years, teamId = career.playerTeamId, wantsOut = false, morale = (driver.morale + 8).coerceAtMost(100)), offer.signingBonus)
        return swapped to NegotiationResult(true, "${driver.name} signed for ${offer.years} season(s).")
    }

    fun tickContracts(career: CareerState): CareerState {
        var next = career
        val released = mutableListOf<DriverState>()
        val kept = next.drivers.map { d ->
            val years = (d.contractYears - 1).coerceAtLeast(0)
            val form = (d.form * 0.6 + (d.points / 20.0 - 2.0)).coerceIn(-8.0, 8.0)
            val value = (d.value * (1.0 + form * 0.01)).toLong().coerceIn(2_000_000, 60_000_000)
            val updated = d.copy(contractYears = years, form = form, value = value)
            if (years == 0) {
                released += updated.copy(teamId = "")
            }
            updated
        }
        next = next.copy(
            drivers = kept.filter { it.contractYears > 0 },
            freeAgents = (next.freeAgents + released).distinctBy { it.id },
        )
        return next
    }

    fun midSeasonSwapAllowed(round: Int): Boolean = round in 6..18

    private fun swapSeat(career: CareerState, incoming: DriverState, bonus: Long): CareerState {
        val playerDrivers = career.driversOf(career.playerTeamId).sortedBy { it.pace }
        val outgoing = playerDrivers.first()
        val remaining = career.drivers.map { d ->
            when (d.id) {
                incoming.id -> incoming
                outgoing.id -> outgoing.copy(teamId = incoming.teamId.takeIf { it != career.playerTeamId } ?: "", contractYears = 0)
                else -> d
            }
        }.filter { it.contractYears > 0 || it.teamId.isNotEmpty() }
        val withIncoming = if (remaining.any { it.id == incoming.id }) remaining else remaining + incoming
        val free = (career.freeAgents.filter { it.id != incoming.id } + outgoing.copy(teamId = "", contractYears = 0))
            .distinctBy { it.id }
        val team = career.playerTeam().copy(budget = career.playerTeam().budget - bonus)
        return career.copy(drivers = withIncoming, freeAgents = free).replaceTeam(team)
    }

    fun toState(template: com.apex.gpm26.model.DriverTemplate, years: Int = 2): DriverState =
        DriverState(
            id = template.id,
            name = template.name,
            teamId = template.teamId,
            country = template.country,
            pace = template.pace,
            raceCraft = template.raceCraft,
            smoothness = template.smoothness,
            wet = template.wet,
            experience = template.experience,
            value = template.value,
            number = template.number,
            salary = SeedData.annualSalary(template.value),
            contractYears = years,
        )
}
