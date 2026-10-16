package com.apex.gpm26

import com.apex.gpm26.career.CareerController
import com.apex.gpm26.career.CareerFactory
import com.apex.gpm26.model.CarStatus
import com.apex.gpm26.model.EngineMode
import com.apex.gpm26.sim.Championship
import com.apex.gpm26.sim.OvertakeModel
import com.apex.gpm26.sim.PitStopModel
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.model.AeroMode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.random.Random

class RaceEngineTest {

    @Test
    fun pointsTable() {
        assertEquals(25, Championship.pointsFor(1))
        assertEquals(18, Championship.pointsFor(2))
        assertEquals(1, Championship.pointsFor(10))
        assertEquals(0, Championship.pointsFor(11))
    }

    @Test
    fun pitDistributionIsMostlyClean() {
        var clean = 0
        repeat(1000) {
            val (o, t) = PitStopModel.roll(90, 5, Random(it))
            if (o.name == "CLEAN") clean++
            assertTrue(t >= 2.1)
        }
        assertTrue(clean in 850..980, "clean=$clean")
    }

    @Test
    fun overtakeLogisticMonotonic() {
        val c = SeedData.circuit(15)
        val slow = OvertakeModel.probability(-0.4, c, AeroMode.Z_MODE, AeroMode.Z_MODE, false, 0.0, 0.0)
        val fast = OvertakeModel.probability(0.8, c, AeroMode.X_MODE, AeroMode.Z_MODE, true, 0.0, 0.0)
        assertTrue(fast > slow)
    }

    @Test
    fun fullRaceClassifiesField() {
        val controller = CareerController(CareerFactory.newCareer("TM_PAP", now = 1L, seed = 7))
        controller.acceptDisclaimer()
        controller.startWeekend()
        repeat(3) { controller.runPractice(it + 1, com.apex.gpm26.sim.PracticeFocus.RACE_PACE) }
        controller.runQualifying(1)
        controller.runQualifying(2)
        controller.runQualifying(3)
        val after = controller.finishRace()
        val rows = after.weekend!!.raceResults
        assertEquals(22, rows.size)
        assertEquals(22, rows.map { it.position }.toSet().size)
        val classified = rows.count { it.classified || it.status == CarStatus.DNF || it.status == CarStatus.DSQ }
        assertEquals(22, classified)
        assertTrue(rows.sumOf { it.points } <= 25 + 18 + 15 + 12 + 10 + 8 + 6 + 4 + 2 + 1 + 1)
        assertTrue(after.playerTeam().constructorPoints >= 0)
    }

    @Test
    fun liveTicksReachChequeredFlag() {
        val controller = CareerController(CareerFactory.newCareer("TM_RBD", now = 2L, seed = 11))
        controller.startWeekend()
        controller.runQualifying(1)
        controller.runQualifying(2)
        controller.runQualifying(3)
        controller.prepareRace()
        var guard = 0
        var snap = controller.tickRace(30)
        while (!snap.finished && guard < 200_000) {
            snap = controller.tickRace(120)
            guard += 120
        }
        assertTrue(snap.finished, "race did not finish in $guard ticks")
        assertEquals(22, snap.cars.size)
        assertTrue(snap.lap >= snap.totalLaps - 1)
    }

    @Test
    fun engineModesExist() {
        assertEquals(4, EngineMode.entries.size)
        assertTrue(EngineMode.QUALY_OVERRIDE.power > EngineMode.ATTACK.power)
        assertTrue(EngineMode.LIFT_AND_COAST.iceWear < EngineMode.BALANCED.iceWear)
    }
}
