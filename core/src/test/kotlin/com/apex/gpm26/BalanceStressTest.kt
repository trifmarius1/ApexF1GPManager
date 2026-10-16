package com.apex.gpm26

import com.apex.gpm26.career.CareerFactory
import com.apex.gpm26.model.CarSetup
import com.apex.gpm26.model.CarStatus
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.sim.DynamicWeatherSystem
import com.apex.gpm26.sim.RaceCarInput
import com.apex.gpm26.sim.RaceInput
import com.apex.gpm26.sim.RacePhysicsEngine
import com.apex.gpm26.sim.RivalAIStrategy
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class BalanceStressTest {

    @Test
    @Tag("stress")
    @Timeout(value = 180, unit = TimeUnit.SECONDS)
    fun tenThousandRacesStayBounded() {
        val career = CareerFactory.newCareer("TM_PAP", now = 99L, seed = 2026)
        val wins = IntArray(career.drivers.size)
        val dnf = IntArray(career.drivers.size)
        val index = career.drivers.mapIndexed { i, d -> d.id to i }.toMap()
        var totalPoints = 0L
        var dsq = 0
        var finished = 0
        val n = 10_000
        val start = System.nanoTime()
        repeat(n) { i ->
            val round = (i % 24) + 1
            val circuit = SeedData.circuit(round)
            val rng = Random(i * 17L + 3)
            val weather = DynamicWeatherSystem.seedWeekend(circuit, rng)
            val shift = i % career.drivers.size
            val field = career.drivers.drop(shift) + career.drivers.take(shift)
            val cars = field.mapIndexed { grid, d ->
                val team = career.team(d.teamId)
                val pu = career.powerUnits.first { it.driverId == d.id }
                val orders = RivalAIStrategy.openingOrders(team.personality, circuit, weather, circuit.availableCompounds, rng)
                RaceCarInput(d, team, pu, grid + 1, orders)
            }
            val input = RaceInput(
                round = round,
                circuit = circuit,
                weather = weather,
                cars = cars,
                setups = career.teams.associate { it.id to CarSetup(discovered = 0.5) },
                // No silent player car. Every entry runs the rival strategy, and pole rotates.
                playerTeamId = "NONE",
                trackEvolution = 0.4,
                ticksPerLap = 12,
            )
            val out = RacePhysicsEngine.simulate(input, rng)
            finished++
            for (row in out.results) {
                val idx = index.getValue(row.driverId)
                if (row.position == 1 && row.classified) wins[idx]++
                if (row.status == CarStatus.DNF) dnf[idx]++
                if (row.status == CarStatus.DSQ) dsq++
                totalPoints += row.points
            }
            assertTrue(out.results.size == 22)
            val positions = out.results.map { it.position }.toSet()
            assertTrue(positions.size == 22)
        }
        val elapsedMs = (System.nanoTime() - start) / 1_000_000
        val maxWinShare = wins.max().toDouble() / n
        val minWinShare = wins.min().toDouble() / n
        val avgDnf = dnf.average() / n
        assertTrue(maxWinShare < 0.45, "one driver won $maxWinShare")
        assertTrue(minWinShare < 0.25)
        assertTrue(avgDnf < 0.18, "dnf rate $avgDnf")
        assertTrue(dsq < n * 22 * 0.15, "dsq=$dsq of ${n * 22}")
        assertTrue(totalPoints > n * 40)
        assertTrue(elapsedMs < 170_000, "too slow: ${elapsedMs}ms")
        println("10000 races in ${elapsedMs}ms maxWin=$maxWinShare avgDnf=$avgDnf dsq=$dsq")
        assertTrue(maxWinShare > 0.02, "wins too even / engine not discriminating")
    }

    @Test
    fun memoryTenConsecutiveRaces() {
        val career = CareerFactory.newCareer("TM_SCI", now = 5L, seed = 3)
        repeat(10) { i ->
            val circuit = SeedData.circuit(i + 1)
            val rng = Random(100 + i)
            val weather = DynamicWeatherSystem.seedWeekend(circuit, rng)
            val cars = career.drivers.mapIndexed { grid, d ->
                RaceCarInput(
                    d,
                    career.team(d.teamId),
                    career.powerUnits.first { it.driverId == d.id },
                    grid + 1,
                    RivalAIStrategy.openingOrders(career.team(d.teamId).personality, circuit, weather, circuit.availableCompounds, rng),
                )
            }
            val out = RacePhysicsEngine.simulate(
                RaceInput(i + 1, circuit, weather, cars, career.teams.associate { it.id to CarSetup() }, "TM_SCI", 0.3, 16),
                rng,
            )
            assertTrue(out.results.size == 22)
        }
        val used = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024)
        assertTrue(used < 400, "heap $used MB")
    }
}
