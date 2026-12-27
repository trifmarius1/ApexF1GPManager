package com.apex.gpm26

import com.apex.gpm26.model.AeroMode
import com.apex.gpm26.model.CarStatus
import com.apex.gpm26.model.EngineMode
import com.apex.gpm26.model.FlagState
import com.apex.gpm26.model.LiveCarSnapshot
import com.apex.gpm26.model.LiveRaceSnapshot
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.model.WeatherSnapshot
import com.apex.gpm26.ui.state.PitWallTelemetryMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PitWallUiStateTest {

    @Test
    fun mapsHeaderAndTimingTowerRowsAccurately() {
        val cars = listOf(
            LiveCarSnapshot(
                driverId = "D2",
                teamId = "TM_SCI",
                name = "Marco Bellini",
                number = 16,
                primary = "#E80020",
                position = 2,
                lap = 18,
                lapDistance = 0.44,
                gapAhead = 0.612,
                interval = 0.612,
                lastLap = 79.1,
                bestLap = 78.8,
                tyre = TyreCompound.C5,
                tyreHealth = 74.0,
                tyreTemp = 99.0,
                fuel = 52.0,
                battery = 62.0,
                engineMode = EngineMode.ATTACK,
                aeroMode = AeroMode.X_MODE,
                status = CarStatus.RUNNING,
                pits = 1,
                momActive = true,
                lapsOnTyre = 9,
            ),
            LiveCarSnapshot(
                driverId = "D1",
                teamId = "TM_PAP",
                name = "Liam Vance",
                number = 4,
                primary = "#FF8000",
                position = 1,
                lap = 18,
                lapDistance = 0.46,
                gapAhead = 0.0,
                interval = 0.0,
                lastLap = 78.9,
                bestLap = 78.4,
                tyre = TyreCompound.C3,
                tyreHealth = 86.0,
                tyreTemp = 93.0,
                fuel = 54.0,
                battery = 88.0,
                engineMode = EngineMode.BALANCED,
                aeroMode = AeroMode.Z_MODE,
                status = CarStatus.RUNNING,
                pits = 1,
                momActive = false,
                lapsOnTyre = 11,
            ),
        )
        val snap = LiveRaceSnapshot(
            lap = 18,
            totalLaps = 57,
            raceTime = 1420.0,
            flag = FlagState.GREEN,
            safetyCarLaps = 0,
            cars = cars,
            weather = WeatherSnapshot(trackTemp = 34.0, waterLevel = 0.0),
            fastestLapDriverId = "D1",
            fastestLapTime = 78.4,
        )

        val header = PitWallTelemetryMapper.mapHeader(snap)
        assertEquals("LAP 18/57", header.lapText)
        assertEquals("GREEN FLAG", header.flagLabel)
        assertEquals("DRY TRACK", header.rainLabel)
        assertFalse(header.isWet)
        assertEquals("Vance", header.leaderName)

        val rows = PitWallTelemetryMapper.mapTimingRows(snap, playerTeamId = "TM_PAP")
        assertEquals(2, rows.size)
        assertEquals(1, rows[0].position)
        assertEquals("LEADER", rows[0].intervalLabel)
        assertEquals("M", rows[0].pirelliLetter)
        assertEquals("Z", rows[0].aeroBadge)
        assertTrue(rows[0].isPlayerTeam)
        assertTrue(rows[0].isFastestLap)

        assertEquals(2, rows[1].position)
        assertEquals("S", rows[1].pirelliLetter)
        assertEquals("X", rows[1].aeroBadge)
        assertTrue(rows[1].overrideActive)
        assertFalse(rows[1].isPlayerTeam)
    }
}
