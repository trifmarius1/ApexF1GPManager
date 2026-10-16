package com.apex.gpm26.management

import com.apex.gpm26.model.CareerState
import com.apex.gpm26.model.RaceResultRow
import com.apex.gpm26.model.SponsorContract
import com.apex.gpm26.model.TeamState
import com.apex.gpm26.seed.SeedData
import kotlin.random.Random

object EconomyService {

    fun prizeMoney(position: Int): Long {
        val table = longArrayOf(
            12_000_000, 9_000_000, 7_500_000, 6_200_000, 5_400_000,
            4_700_000, 4_100_000, 3_600_000, 3_200_000, 2_800_000,
            2_500_000, 2_200_000, 2_000_000, 1_800_000, 1_600_000,
            1_450_000, 1_300_000, 1_150_000, 1_000_000, 900_000,
            800_000, 700_000,
        )
        return table.getOrElse(position - 1) { 500_000 }
    }

    fun constructorBonus(standing: Int): Long =
        (18_000_000L - (standing - 1) * 1_400_000L).coerceAtLeast(2_000_000L)

    fun weeklyCost(team: TeamState): Long =
        750_000L + team.hqLevel * 80_000L + team.facilities.windTunnel * 40_000L

    fun applyRacePayout(career: CareerState, results: List<RaceResultRow>): CareerState {
        var next = career
        val byTeam = results.groupBy { it.teamId }
        for (team in career.teams) {
            val rows = byTeam[team.id].orEmpty()
            var income = 0L
            var bonus = 0L
            for (row in rows) {
                if (row.classified) income += prizeMoney(row.position)
            }
            for (sp in team.sponsors) {
                income += sp.perRace
                if (rows.any { it.position == 1 && it.classified }) bonus += sp.winBonus
                if (rows.any { it.position <= 3 && it.classified }) bonus += sp.podiumBonus
            }
            val salaries = career.driversOf(team.id).sumOf { it.salary / 24 }
            val costs = weeklyCost(team) + salaries
            val updatedSponsors = team.sponsors.map { it.copy(remainingRaces = it.remainingRaces - 1) }
                .filter { it.remainingRaces > 0 }
            val updated = team.copy(
                budget = team.budget + income + bonus - costs,
                sponsors = updatedSponsors,
            )
            next = next.replaceTeam(updated)
        }
        return next
    }

    fun seedSponsors(team: TeamState, rng: Random): TeamState {
        val pool = SeedData.fictionalSponsors.shuffled(rng).take(3 + rng.nextInt(3))
        val contracts = pool.mapIndexed { i, (id, name, base) ->
            val scale = 0.7 + team.hqLevel * 0.08
            SponsorContract(
                id = id,
                name = name,
                slot = i + 1,
                perRace = (base * scale / 24).toLong(),
                podiumBonus = (base * 0.08).toLong(),
                winBonus = (base * 0.18).toLong(),
                remainingRaces = 8 + rng.nextInt(12),
            )
        }
        return team.copy(sponsors = contracts)
    }

    fun signSponsor(team: TeamState, sponsorId: String): TeamState {
        if (team.sponsors.size >= 5) return team
        val src = SeedData.fictionalSponsors.firstOrNull { it.first == sponsorId } ?: return team
        if (team.sponsors.any { it.id == sponsorId }) return team
        val scale = 0.7 + team.hqLevel * 0.08
        val contract = SponsorContract(
            id = src.first,
            name = src.second,
            slot = team.sponsors.size + 1,
            perRace = (src.third * scale / 24).toLong(),
            podiumBonus = (src.third * 0.08).toLong(),
            winBonus = (src.third * 0.18).toLong(),
            remainingRaces = 12,
        )
        return team.copy(sponsors = team.sponsors + contract)
    }
}
