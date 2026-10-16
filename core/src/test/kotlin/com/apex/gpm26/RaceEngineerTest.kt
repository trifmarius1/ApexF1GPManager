package com.apex.gpm26

import com.apex.gpm26.career.CareerController
import com.apex.gpm26.career.CareerFactory
import com.apex.gpm26.model.AeroMode
import com.apex.gpm26.model.CarStatus
import com.apex.gpm26.model.DnfCause
import com.apex.gpm26.model.EngineMode
import com.apex.gpm26.model.FlagState
import com.apex.gpm26.model.LiveCarSnapshot
import com.apex.gpm26.model.LiveRaceSnapshot
import com.apex.gpm26.model.RaceOrders
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.model.WeatherSnapshot
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.sim.CallKind
import com.apex.gpm26.sim.Championship
import com.apex.gpm26.sim.RaceEngineer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RaceEngineerTest {

    private val circuit = SeedData.circuit(1)

    @Test
    fun safetyCarOpensThePitWindow() {
        val me = car(position = 4, tyreHealth = 60.0, interval = 8.0)
        val call = RaceEngineer.advise(me, snap(flag = FlagState.SAFETY_CAR, cars = listOf(me)), circuit)
        assertEquals(CallKind.SAFETY_WINDOW, call.kind)
        assertTrue(call.suggestPit)
        assertTrue(call.suggestCompound != null)
    }

    @Test
    fun oneDryCompoundLateInADryRaceIsAPenaltyWarning() {
        val me = car(position = 6, tyreHealth = 70.0, interval = 12.0, lap = 40, dryCompounds = 1)
        val call = RaceEngineer.advise(me, snap(lap = 40, cars = listOf(me)), circuit)
        assertEquals(CallKind.COMPOUND_RULE, call.kind)
        assertTrue(call.suggestPit)
        assertTrue(call.suggestCompound != me.tyre)
    }

    @Test
    fun closeGapOnADeadTyreIsAnUndercut() {
        val ahead = car(id = "A", position = 3, tyreHealth = 80.0, interval = 0.0)
        val me = car(id = "B", position = 4, tyreHealth = 40.0, interval = 1.4, lap = 18)
        val call = RaceEngineer.advise(me, snap(lap = 18, cars = listOf(ahead, me)), circuit)
        assertEquals(CallKind.UNDERCUT, call.kind)
        assertTrue(call.suggestPit)
    }

    @Test
    fun fresherTyreWithACarBehindIsAnOvercut() {
        val me = car(position = 5, tyreHealth = 78.0, interval = 6.0, lap = 16)
        val behind = car(id = "Z", position = 6, tyreHealth = 40.0, interval = 1.2, lap = 16)
        val call = RaceEngineer.advise(me, snap(lap = 16, cars = listOf(me, behind)), circuit)
        assertEquals(CallKind.OVERCUT, call.kind)
        assertFalse(call.suggestPit)
    }

    @Test
    fun overrideOnlyInsideTheLegalWindow() {
        val me = car(position = 3, tyreHealth = 90.0, interval = 0.6, battery = 40.0, lap = 8, dryCompounds = 2)
        val call = RaceEngineer.advise(me, snap(lap = 8, cars = listOf(me)), circuit)
        assertEquals(CallKind.MOM, call.kind)
    }

    @Test
    fun fastestLapPointIsOfferedLateAndInThePoints() {
        val me = car(position = 4, tyreHealth = 50.0, interval = 9.0, lap = 54, dryCompounds = 2, battery = 10.0)
        val call = RaceEngineer.advise(
            me,
            snap(lap = 54, cars = listOf(me), fastest = "someone-else"),
            circuit,
        )
        assertEquals(CallKind.FASTEST_LAP, call.kind)
    }

    @Test
    fun holdStationBlocksOnlyTheTeammate() {
        val orders = RaceOrders(holdStation = true)
        assertFalse(orders.allowsPassOn("TM_PAP", "TM_PAP"))
        assertTrue(orders.allowsPassOn("TM_RBD", "TM_PAP"))
        assertTrue(RaceOrders().allowsPassOn("TM_PAP", "TM_PAP"))
    }

    @Test
    fun fastestLapPointRequiresATopTenFinish() {
        assertEquals(1, Championship.fastestLapBonus(10, hasFastestLap = true, classified = true))
        assertEquals(0, Championship.fastestLapBonus(11, hasFastestLap = true, classified = true))
        assertEquals(0, Championship.fastestLapBonus(1, hasFastestLap = false, classified = true))
        assertEquals(0, Championship.fastestLapBonus(1, hasFastestLap = true, classified = false))
    }

    @Test
    fun wingLocksWhenParcFermeStarts() {
        val career = CareerController(CareerFactory.newCareer("TM_PAP", now = 3L, seed = 2))
        career.startWeekend()
        career.setWing(80)
        assertEquals(80, career.state.weekend!!.setup.wing)
        career.runQualifying(1)
        career.setWing(20)
        assertEquals(80, career.state.weekend!!.setup.wing)
        val before = career.state.weekend!!.setup
        career.runPractice(2, com.apex.gpm26.sim.PracticeFocus.QUALI_SIM)
        assertEquals(before.wing, career.state.weekend!!.setup.wing)
    }

    private fun snap(
        flag: FlagState = FlagState.GREEN,
        lap: Int = 10,
        cars: List<LiveCarSnapshot>,
        fastest: String? = null,
        water: Double = 0.0,
    ) = LiveRaceSnapshot(
        lap = lap,
        totalLaps = circuit.laps,
        raceTime = lap * circuit.refLapSeconds,
        flag = flag,
        safetyCarLaps = if (flag == FlagState.SAFETY_CAR) 2 else 0,
        cars = cars,
        weather = WeatherSnapshot(waterLevel = water),
        fastestLapDriverId = fastest,
    )

    private fun car(
        id: String = "ME",
        position: Int,
        tyreHealth: Double,
        interval: Double,
        lap: Int = 10,
        dryCompounds: Int = 1,
        battery: Double = 50.0,
        tyre: TyreCompound = TyreCompound.C3,
    ) = LiveCarSnapshot(
        driverId = id,
        teamId = "TM_PAP",
        name = "Test $id",
        number = position,
        primary = "#FF8000",
        position = position,
        lap = lap,
        lapDistance = 0.4,
        gapAhead = interval,
        interval = interval,
        lastLap = 90.0,
        bestLap = 88.0,
        tyre = tyre,
        tyreHealth = tyreHealth,
        tyreTemp = 90.0,
        fuel = 40.0,
        battery = battery,
        engineMode = EngineMode.BALANCED,
        aeroMode = AeroMode.Z_MODE,
        status = CarStatus.RUNNING,
        pits = if (dryCompounds > 1) 1 else 0,
        dnfCause = DnfCause.NONE,
        lapsOnTyre = 12,
        dryCompoundsUsed = dryCompounds,
    )
}
