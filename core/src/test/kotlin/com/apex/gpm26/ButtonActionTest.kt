package com.apex.gpm26

import com.apex.gpm26.career.CareerController
import com.apex.gpm26.career.CareerFactory
import com.apex.gpm26.roster.RosterImporter
import com.apex.gpm26.seed.SeedData
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ButtonActionTest {

    @Test
    fun preparingRaceTwiceAfterFinishDoesNotDuplicateResults() {
        val c = CareerController(CareerFactory.newCareer(SeedData.teams.first().id, seed = 7))
        c.startWeekend()
        c.prepareRace()
        c.finishRace()
        val once = c.state.results.size
        val points = c.state.drivers.sumOf { it.points }
        c.prepareRace()
        c.finishRace()
        assertEquals(once, c.state.results.size)
        assertEquals(points, c.state.drivers.sumOf { it.points })
        assertTrue(once > 0)
    }

    @Test
    fun importedRosterUpdatesMatchingIdsAndReportsMisses() {
        val team = SeedData.teams.first()
        val driver = SeedData.drivers.first { it.teamId == team.id }
        val c = CareerController(CareerFactory.newCareer(team.id, seed = 3))
        val (matched, msg) = c.applyImportedRoster(
            teams = listOf(team.copy(name = "Renamed Works")),
            drivers = listOf(driver.copy(name = "Renamed Driver")),
        )
        assertEquals("Renamed Works", matched.teams.first { it.id == team.id }.name)
        assertEquals("Renamed Driver", matched.drivers.first { it.id == driver.id }.name)
        assertTrue(msg.startsWith("Applied roster"))

        val miss = c.applyImportedRoster(
            teams = listOf(team.copy(id = "TM_ZZZ", name = "Nobody")),
            drivers = emptyList(),
        )
        assertTrue(miss.second.contains("none of its IDs match"))
    }

    @Test
    fun bundledSampleRosterParses() {
        val raw = java.io.File("../app/src/main/assets/sample_roster.json").takeIf { it.exists() }
            ?: java.io.File("app/src/main/assets/sample_roster.json")
        if (!raw.exists()) return
        val parsed = RosterImporter.parse(raw.readText())
        assertTrue(parsed.ok, parsed.errors.joinToString())
    }
}
