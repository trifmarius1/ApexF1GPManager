package com.apex.gpm26

import com.apex.gpm26.career.CareerController
import com.apex.gpm26.career.CareerFactory
import com.apex.gpm26.career.debriefRows
import com.apex.gpm26.model.WeekendPhase
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DebriefTest {

    private fun bonus(row: com.apex.gpm26.model.RaceResultRow) =
        if (row.fastestLap && row.classified && row.position in 1..10) 1 else 0


    @Test
    fun skipRaceProducesFullDebriefPack() {
        val c = CareerController(CareerFactory.newCareer("TM_PAP", now = 9L, seed = 21))
        c.startWeekend()
        val after = c.finishRace()
        val rows = after.debriefRows()
        assertEquals(22, rows.size)
        assertEquals(22, rows.map { it.position }.toSet().size)
        assertTrue(after.lastDebrief != null)
        assertTrue(after.weekend?.raceResults?.size == 22)
        assertTrue(after.weekend?.race?.cars?.isNotEmpty() == true)
        assertTrue(rows.any { it.teamId == after.playerTeamId })
        val pts = after.playerTeam().constructorPoints
        c.finishRace()
        assertEquals(pts, c.state.playerTeam().constructorPoints)
        assertEquals(WeekendPhase.PODIUM, c.state.weekend?.phase)
    }

    @Test
    fun podiumLeadersScoreChampionshipPoints() {
        val c = CareerController(CareerFactory.newCareer("TM_RBD", now = 11L, seed = 44))
        c.startWeekend()
        val rows = c.finishRace().debriefRows()
        val p1 = rows.first { it.position == 1 }
        val p2 = rows.first { it.position == 2 }
        val p3 = rows.first { it.position == 3 }
        assertEquals(25 + bonus(p1), p1.points, "P1 ${p1.driverId} status=${p1.status} compounds=${p1.compoundsUsed}")
        assertEquals(18 + bonus(p2), p2.points, "P2 ${p2.driverId} status=${p2.status}")
        assertEquals(15 + bonus(p3), p3.points)
        assertTrue(p1.classified)
        assertTrue(rows.filter { it.classified }.sumOf { it.points } >= 25 + 18 + 15)
    }
}
