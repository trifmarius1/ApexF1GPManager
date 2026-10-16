package com.apex.gpm26

import com.apex.gpm26.career.CareerController
import com.apex.gpm26.career.CareerFactory
import com.apex.gpm26.career.SaveCodec
import com.apex.gpm26.legal.Legal
import com.apex.gpm26.management.EconomyService
import com.apex.gpm26.management.FacilityService
import com.apex.gpm26.management.ResearchService
import com.apex.gpm26.model.FacilityType
import com.apex.gpm26.model.MarketOffer
import com.apex.gpm26.model.RdDepartment
import com.apex.gpm26.roster.RosterImporter
import com.apex.gpm26.seed.SeedData
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ManagementSaveRosterTest {

    @Test
    fun legalNamesAvoidKnownMarks() {
        val names = (
            SeedData.teams.map { it.name } +
                SeedData.circuits.map { it.name } +
                SeedData.drivers.map { it.name }
            ).map { it.lowercase() }
        val banned = listOf(
            "red bull", "ferrari", "mercedes", "haas", "alpine",
            "formula one", "formula 1", "silverstone", "yas marina",
            "bottas", "perez", "colapinto", "bearman", "lindblad",
            "bortoleto", "leclerc",
        )
        for (b in banned) {
            assertTrue(names.none { it.contains(b) }, "banned token '$b' leaked in $names")
        }
        assertEquals("Ridge Peak Dynamics", SeedData.team("TM_RBD").name)
        assertEquals("Valter Boman", SeedData.driver("DRV_VBO").name)
        assertEquals("Serj Peralta", SeedData.driver("DRV_SPE").name)
        assertTrue(Legal.DISCLAIMER.contains("not affiliated"))
        assertFalse(Legal.DISCLAIMER.contains("endorsed by Formula One Group"))
    }

    @Test
    fun seedHas22Drivers11Teams24Rounds() {
        assertEquals(11, SeedData.teams.size)
        assertEquals(22, SeedData.drivers.size)
        assertEquals(24, SeedData.circuits.size)
        assertTrue(SeedData.drivers.groupBy { it.teamId }.all { it.value.size == 2 })
    }

    @Test
    fun economyPrizeAndCosts() {
        assertEquals(12_000_000, EconomyService.prizeMoney(1))
        val team = CareerFactory.newCareer("TM_DGP", 1L, 1).playerTeam()
        assertTrue(EconomyService.weeklyCost(team) > 0)
        assertTrue(ResearchService.upgradeCost(5) > ResearchService.upgradeCost(1))
        assertTrue(FacilityService.cost(FacilityType.HQ, 4) > FacilityService.cost(FacilityType.HQ, 1))
    }

    @Test
    fun rdAndFacilitySpendBudget() {
        val c = CareerController(CareerFactory.newCareer("TM_PAP", 1L, 4))
        val before = c.state.playerTeam().budget
        val (_, msg) = c.upgradeRd(RdDepartment.AERODYNAMICS)
        assertTrue(c.state.playerTeam().budget < before, msg)
        val b2 = c.state.playerTeam().budget
        c.upgradeFacility(FacilityType.PIT_CREW)
        assertTrue(c.state.playerTeam().budget <= b2)
    }

    @Test
    fun saveRoundTripPreservesCareer() {
        val c = CareerController(CareerFactory.newCareer("TM_SAM", 42L, 9))
        c.acceptDisclaimer()
        c.startWeekend()
        c.runPractice(1, com.apex.gpm26.sim.PracticeFocus.AERO)
        val json = SaveCodec.encode(c.state)
        val restored = SaveCodec.decode(json)
        assertEquals(c.state.careerId, restored.careerId)
        assertEquals(c.state.playerTeamId, restored.playerTeamId)
        assertEquals(c.state.drivers.size, restored.drivers.size)
        assertEquals(true, restored.disclaimerAccepted)
        assertEquals(c.state.weekend!!.practice.fp1Complete, restored.weekend!!.practice.fp1Complete)
        val again = SaveCodec.roundTrip(restored)
        assertEquals(json, SaveCodec.encode(again))
    }

    @Test
    fun saveSurvivesProcessDeathSimulation() {
        val c = CareerController(CareerFactory.newCareer("TM_GHR", 8L, 2))
        c.startWeekend()
        c.runQualifying(1)
        val disk = SaveCodec.encode(c.state)
        val revived = CareerController(SaveCodec.decode(disk))
        assertEquals(c.state.weekend!!.quali.q1.size, revived.state.weekend!!.quali.q1.size)
        assertEquals(c.state.currentRound, revived.state.currentRound)
    }

    @Test
    fun rosterImporterRejectsMalice() {
        val bomb = """{"teams":[{"id":"../ETC","name":"<script>","country":"XX","primary":"red","secondary":"#000","accent":"#fff","budget":1}],"drivers":[]}"""
        val r = RosterImporter.parse(bomb)
        assertFalse(r.ok)
        val huge = "x".repeat(RosterImporter.MAX_BYTES + 10)
        assertFalse(RosterImporter.parse(huge).ok)
        val alias = """{"real_alias":"secret","teams":[{"id":"TM_ONE","name":"One GP","country":"GBR","primary":"#111111","secondary":"#222222","accent":"#333333","budget":100000000,"hq":3,"aero":80,"chassis":80,"powerUnit":80,"pit":80}],"drivers":[{"id":"DRV_ONE","name":"Ada Volt","teamId":"TM_ONE","country":"GBR","pace":80,"raceCraft":80,"smoothness":80,"wet":80,"experience":70,"value":5000000,"number":9}]}"""
        val a = RosterImporter.parse(alias)
        assertTrue(a.errors.any { it.contains("alias", ignoreCase = true) } || a.ok)
        if (a.ok) {
            assertTrue(a.drivers.none { it.name.contains("secret") })
        }
    }

    @Test
    fun rosterImporterAcceptsCleanFile() {
        val raw = """
            {"teams":[{"id":"TM_ONE","name":"Aurora GP","country":"GBR","primary":"#112233","secondary":"#445566","accent":"#778899","budget":100000000,"hq":3,"aero":80,"chassis":81,"powerUnit":82,"pit":79,"personality":"TECHNICAL","goal":"MIDFIELD"}],
             "drivers":[{"id":"DRV_ONE","name":"Ada Volt","teamId":"TM_ONE","country":"GBR","pace":88,"raceCraft":84,"smoothness":80,"wet":79,"experience":70,"value":8000000,"number":9},
                        {"id":"DRV_TWO","name":"Nico Vale","teamId":"TM_ONE","country":"ESP","pace":82,"raceCraft":80,"smoothness":81,"wet":77,"experience":66,"value":5000000,"number":14}]}
        """.trimIndent()
        val r = RosterImporter.parse(raw)
        assertTrue(r.ok, r.errors.toString())
        assertEquals("Aurora GP", r.teams.single().name)
        assertEquals(2, r.drivers.size)
    }

    @Test
    fun negotiationRejectsEmptyBudgetDeal() {
        val c = CareerController(CareerFactory.newCareer("TM_ASH", 3L, 3))
        val agent = c.state.freeAgents.first()
        val (s, res) = c.negotiate(MarketOffer(agent.id, salary = 1000, years = 1, signingBonus = 0, fromTeamId = "TM_ASH"))
        assertFalse(res.accepted)
        assertEquals(c.state.freeAgents.size, s.freeAgents.size)
    }

    @Test
    fun navigationStressFiveHundredTransitions() {
        val c = CareerController(CareerFactory.newCareer("TM_BAR", 10L, 5))
        var hops = 0
        fun hop() { hops++ }
        c.acceptDisclaimer(); hop()
        c.completeTutorial(); hop()
        repeat(3) {
            c.startWeekend(); hop()
            c.runPractice(1, com.apex.gpm26.sim.PracticeFocus.TYRES); hop()
            c.runPractice(2, com.apex.gpm26.sim.PracticeFocus.AERO); hop()
            c.runPractice(3, com.apex.gpm26.sim.PracticeFocus.QUALI_SIM); hop()
            c.runQualifying(1); hop()
            c.runQualifying(2); hop()
            c.runQualifying(3); hop()
            c.finishRace(); hop()
            c.closePodium(); hop()
            c.finishDebrief(); hop()
            c.advanceToNextRound(); hop()
            c.focusRd(RdDepartment.CHASSIS); hop()
            c.signSponsor("SP_VTX"); hop()
        }
        while (hops < 500) {
            c.setHaptics(hops % 2 == 0); hop()
            c.setReduceMotion(hops % 3 == 0); hop()
            c.setRaceSpeed(1 + hops % 8); hop()
        }
        assertTrue(hops >= 500)
        assertTrue(c.state.currentRound >= 4)
        assertTrue(c.state.disclaimerAccepted)
    }
}
