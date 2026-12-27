package com.apex.gpm26.career

import com.apex.gpm26.management.DriverMarket
import com.apex.gpm26.management.EconomyService
import com.apex.gpm26.management.FacilityService
import com.apex.gpm26.management.ResearchService
import com.apex.gpm26.model.CareerState
import com.apex.gpm26.model.CarSetup
import com.apex.gpm26.model.FacilityType
import com.apex.gpm26.model.LiveRaceSnapshot
import com.apex.gpm26.model.MarketOffer
import com.apex.gpm26.model.NegotiationResult
import com.apex.gpm26.model.QualiState
import com.apex.gpm26.model.RaceOrders
import com.apex.gpm26.model.RdDepartment
import com.apex.gpm26.model.WeekendPhase
import com.apex.gpm26.model.WeekendState
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.sim.Championship
import com.apex.gpm26.sim.DynamicWeatherSystem
import com.apex.gpm26.sim.PracticeEngine
import com.apex.gpm26.sim.PracticeFocus
import com.apex.gpm26.sim.PowerUnitModel
import com.apex.gpm26.sim.QualiEntrant
import com.apex.gpm26.sim.QualifyingEngine
import com.apex.gpm26.sim.RaceCarInput
import com.apex.gpm26.sim.RaceInput
import com.apex.gpm26.sim.RaceOutcome
import com.apex.gpm26.sim.RaceSession
import com.apex.gpm26.sim.RivalAIStrategy
import kotlin.random.Random

class CareerController(
    initial: CareerState,
    private val rng: Random = Random(initial.careerId.hashCode()),
) {
    var state: CareerState = initial
        private set

    var liveRace: RaceSession? = null
        private set

    fun acceptDisclaimer(): CareerState {
        state = state.copy(disclaimerAccepted = true, lastSavedAt = now())
        return state
    }

    fun completeTutorial(): CareerState {
        state = state.copy(tutorialCompleted = true, lastSavedAt = now())
        return state
    }

    fun setReduceMotion(value: Boolean): CareerState {
        state = state.copy(reduceMotion = value)
        return state
    }

    fun setHaptics(value: Boolean): CareerState {
        state = state.copy(haptics = value)
        return state
    }

    fun setRaceSpeed(speed: Int): CareerState {
        state = state.copy(raceSpeed = speed.coerceIn(1, 16))
        return state
    }

    fun startWeekend(): CareerState {
        val circuit = SeedData.circuit(state.currentRound)
        val weather = DynamicWeatherSystem.seedWeekend(circuit, rng)
        val orders = state.driversOf(state.playerTeamId).associate { d ->
            d.id to RaceOrders(
                startCompound = circuit.availableCompounds.maxBy { it.grip },
            )
        }
        state = state.copy(
            weekend = WeekendState(
                round = state.currentRound,
                phase = WeekendPhase.PADDOCK,
                weather = weather,
                playerOrders = orders,
            ),
            lastSavedAt = now(),
        )
        return state
    }

    fun runPractice(session: Int, focus: PracticeFocus): CareerState {
        val weekend = state.weekend ?: startWeekend().weekend!!
        if (weekend.parcFerme) return state
        val circuit = SeedData.circuit(state.currentRound)
        val team = state.playerTeam()
        val (setup, practice) = PracticeEngine.run(
            session, circuit, weekend.weather, team, weekend.setup, weekend.practice, focus, rng,
        )
        val phase = when (session) {
            1 -> WeekendPhase.FP1
            2 -> WeekendPhase.FP2
            else -> WeekendPhase.FP3
        }
        val evo = weekend.trackEvolution + 0.12 + if (weekend.weather.waterLevel > 0.8) -0.2 else 0.08
        state = state.copy(
            weekend = weekend.copy(
                phase = phase,
                setup = setup,
                practice = practice,
                trackEvolution = evo.coerceIn(0.0, 1.4),
            ),
        )
        return state
    }

    fun runQualifying(session: Int): CareerState {
        val weekend = state.weekend ?: startWeekend().weekend!!
        val circuit = SeedData.circuit(state.currentRound)
        val field = state.drivers.map { d ->
            QualiEntrant(
                driver = d,
                team = state.team(d.teamId),
                pu = state.powerUnits.first { it.driverId == d.id },
                setup = if (d.teamId == state.playerTeamId) weekend.setup else CarSetup(discovered = 0.45),
            )
        }
        val already = when (session) {
            2 -> weekend.quali.eliminatedQ1.toSet()
            3 -> (weekend.quali.eliminatedQ1 + weekend.quali.eliminatedQ2).toSet()
            else -> emptySet()
        }
        val laps = QualifyingEngine.runSession(
            sessionIndex = session,
            circuit = circuit,
            weather = weekend.weather,
            field = field,
            alreadyOut = already,
            trackEvolution = weekend.trackEvolution + 0.2,
            rng = rng,
        )
        val quali = when (session) {
            1 -> weekend.quali.copy(q1 = laps)
            2 -> weekend.quali.copy(q2 = laps)
            else -> weekend.quali.copy(q3 = laps)
        }
        val advanced = QualifyingEngine.applyEliminations(quali, session, state.drivers.size)
        val phase = when (session) {
            1 -> WeekendPhase.Q1
            2 -> WeekendPhase.Q2
            else -> WeekendPhase.Q3
        }
        val parc = session >= 1
        state = state.copy(weekend = weekend.copy(phase = phase, quali = advanced, parcFerme = parc))
        return state
    }

    fun prepareRace(): CareerState {
        val weekend = state.weekend ?: return state
        if (weekend.raceResults.isNotEmpty()) return state
        var quali = weekend.quali
        if (quali.grid.isEmpty()) {
            if (quali.q1.isEmpty()) runQualifying(1)
            if (state.weekend!!.quali.q2.isEmpty()) runQualifying(2)
            if (state.weekend!!.quali.q3.isEmpty()) runQualifying(3)
            quali = state.weekend!!.quali
        }
        val penalties = state.powerUnits.associate { it.driverId to it.pendingGridPenalty }
        val grid = QualifyingEngine.applyGridPenalties(quali.grid, penalties)
        val consumed = state.powerUnits.map { pu ->
            val (_, next) = PowerUnitModel.consumeGridPenalty(pu)
            next
        }
        state = state.copy(
            powerUnits = consumed,
            weekend = state.weekend!!.copy(
                phase = WeekendPhase.RACE,
                quali = quali.copy(grid = grid),
            ),
        )
        liveRace = RaceSession(buildRaceInput(), rng)
        state = state.copy(weekend = state.weekend!!.copy(race = liveRace!!.snapshot()))
        return state
    }

    fun tickRace(ticks: Int = 1): LiveRaceSnapshot {
        val session = liveRace ?: run {
            prepareRace()
            liveRace!!
        }
        val snap = session.step(ticks)
        state = state.copy(weekend = state.weekend!!.copy(race = snap, phase = WeekendPhase.RACE))
        if (snap.finished) finishRace()
        return snap
    }

    fun finishRace(): CareerState {
        val existing = state.weekend?.raceResults.orEmpty()
        if (liveRace == null && existing.isNotEmpty() &&
            state.weekend?.phase in setOf(WeekendPhase.PODIUM, WeekendPhase.DEBRIEF, WeekendPhase.COMPLETE)
        ) {
            return state
        }
        val session = liveRace
        val outcome: RaceOutcome = if (session != null) {
            if (!session.snapshot().finished) session.runToFinish() else session.outcome()
        } else {
            prepareRace()
            liveRace!!.runToFinish()
        }
        liveRace = null
        applyOutcome(outcome)
        return state
    }

    fun setWing(wing: Int): CareerState {
        val weekend = state.weekend ?: return state
        if (weekend.parcFerme) return state
        state = state.copy(weekend = weekend.copy(setup = weekend.setup.copy(wing = wing.coerceIn(10, 90))))
        return state
    }

    fun setOrders(driverId: String, orders: RaceOrders): CareerState {
        val weekend = state.weekend ?: return state
        val nextOrders = weekend.playerOrders + (driverId to orders)
        state = state.copy(weekend = weekend.copy(playerOrders = nextOrders))
        liveRace?.applyPlayerOrders(driverId, orders)
        return state
    }

    fun upgradeRd(dept: RdDepartment): Pair<CareerState, String> {
        val (team, msg) = ResearchService.tryStartUpgrade(state.playerTeam(), dept)
        state = state.replaceTeam(team)
        return state to msg
    }

    fun focusRd(dept: RdDepartment): CareerState {
        state = state.replaceTeam(ResearchService.setFocus(state.playerTeam(), dept))
        return state
    }

    fun upgradeFacility(type: FacilityType): Pair<CareerState, String> {
        val (team, msg) = FacilityService.upgrade(state.playerTeam(), type)
        state = state.replaceTeam(team)
        return state to msg
    }

    fun replaceComponent(driverId: String, component: String): CareerState {
        val pu = state.powerUnits.first { it.driverId == driverId }
        state = state.replacePu(PowerUnitModel.takeNewComponent(pu, component))
        return state
    }

    fun negotiate(offer: MarketOffer): Pair<CareerState, NegotiationResult> {
        val (next, result) = DriverMarket.negotiate(state, offer, rng)
        state = next
        return state to result
    }

    fun applyImportedRoster(
        teams: List<com.apex.gpm26.model.TeamTemplate>,
        drivers: List<com.apex.gpm26.model.DriverTemplate>,
    ): Pair<CareerState, String> {
        var teamHits = 0
        var driverHits = 0
        val nextTeams = state.teams.map { team ->
            val imported = teams.firstOrNull { it.id == team.id } ?: return@map team
            teamHits++
            team.copy(
                name = imported.name,
                country = imported.country,
                primary = imported.primary,
                secondary = imported.secondary,
                accent = imported.accent,
            )
        }
        fun patchDriver(d: com.apex.gpm26.model.DriverState): com.apex.gpm26.model.DriverState {
            val imported = drivers.firstOrNull { it.id == d.id } ?: return d
            driverHits++
            return d.copy(
                name = imported.name,
                country = imported.country,
                pace = imported.pace,
                raceCraft = imported.raceCraft,
                smoothness = imported.smoothness,
                wet = imported.wet,
                experience = imported.experience,
                number = imported.number,
            )
        }
        state = state.copy(
            teams = nextTeams,
            drivers = state.drivers.map(::patchDriver),
            freeAgents = state.freeAgents.map(::patchDriver),
            lastSavedAt = now(),
        )
        val msg = if (teamHits == 0 && driverHits == 0) {
            "Roster validated, but none of its IDs match this career. Nothing was renamed."
        } else {
            "Applied roster: $teamHits teams, $driverHits drivers updated."
        }
        return state to msg
    }

    fun signSponsor(id: String): CareerState {
        state = state.replaceTeam(EconomyService.signSponsor(state.playerTeam(), id))
        return state
    }

    fun finishDebrief(): CareerState {
        val weekend = state.weekend ?: return state
        state = state.copy(weekend = weekend.copy(phase = WeekendPhase.COMPLETE), lastSavedAt = now())
        return state
    }

    fun advanceToNextRound(): CareerState {
        val weekend = state.weekend
        check(weekend != null && (weekend.phase == WeekendPhase.DEBRIEF || weekend.phase == WeekendPhase.COMPLETE)) {
            "Debrief the race before travelling."
        }
        if (state.currentRound >= 24) {
            state = state.copy(weekend = weekend.copy(phase = WeekendPhase.COMPLETE))
            return state
        }
        state = ResearchService.tickRound(state)
        val nextRound = state.currentRound + 1
        state = state.copy(
            currentRound = nextRound,
            weekend = null,
            calendar = state.calendar.map { if (it.round == weekend.round) it.copy(completed = true) else it },
            lastSavedAt = now(),
        )
        return state
    }

    fun standingsDrivers(): List<Pair<com.apex.gpm26.model.DriverState, Int>> =
        state.drivers.sortedWith(compareByDescending<com.apex.gpm26.model.DriverState> { it.points }.thenByDescending { it.wins })
            .map { it to it.points }

    fun standingsConstructors(): List<Pair<com.apex.gpm26.model.TeamState, Int>> =
        state.teams.sortedWith(compareByDescending<com.apex.gpm26.model.TeamState> { it.constructorPoints }.thenByDescending { it.wins })
            .map { it to it.constructorPoints }

    private fun applyOutcome(outcome: RaceOutcome) {
        var next = state
        val results = outcome.results
        next = next.copy(
            results = next.results + results,
            powerUnits = outcome.powerUnits,
        )
        for (row in results) {
            val d = next.driver(row.driverId)
            val updated = d.copy(
                points = d.points + row.points,
                wins = d.wins + if (row.position == 1 && row.classified) 1 else 0,
                podiums = d.podiums + if (row.position <= 3 && row.classified) 1 else 0,
                dnfs = d.dnfs + if (row.status.name == "DNF") 1 else 0,
                form = (d.form * 0.7 + formDelta(row.position, row.classified)).coerceIn(-8.0, 8.0),
            )
            next = next.replaceDriver(updated)
        }
        for (team in next.teams) {
            val rows = results.filter { it.teamId == team.id }
            val pts = rows.sumOf { it.points }
            val wins = rows.count { it.position == 1 && it.classified }
            val pods = rows.count { it.position <= 3 && it.classified }
            next = next.replaceTeam(
                team.copy(
                    constructorPoints = team.constructorPoints + pts,
                    wins = team.wins + wins,
                    podiums = team.podiums + pods,
                    morale = (team.morale + if (wins > 0) 6 else if (pods > 0) 3 else -1).coerceIn(20, 100),
                ),
            )
        }
        next = EconomyService.applyRacePayout(next, results)
        val playerRows = results.filter { it.teamId == next.playerTeamId }
        val circuitId = SeedData.circuit(next.currentRound).id
        next = next.copy(
            lastDebrief = com.apex.gpm26.model.DebriefPack(
                round = next.currentRound,
                circuitId = circuitId,
                results = results,
                snapshot = outcome.finalSnapshot,
            ),
            weekend = next.weekend?.copy(
                phase = WeekendPhase.PODIUM,
                raceResults = results,
                race = outcome.finalSnapshot,
            ),
            calendar = next.calendar.map {
                if (it.round == next.currentRound) it.copy(
                    completed = true,
                    playerPosition1 = playerRows.minByOrNull { r -> r.position }?.position,
                    playerPosition2 = playerRows.maxByOrNull { r -> r.position }?.position,
                ) else it
            },
            lastSavedAt = now(),
        )
        state = next
    }

    fun closePodium(): CareerState {
        val weekend = state.weekend ?: return state
        state = state.copy(weekend = weekend.copy(phase = WeekendPhase.DEBRIEF))
        return state
    }

    private fun buildRaceInput(): RaceInput {
        val weekend = state.weekend!!
        val circuit = SeedData.circuit(state.currentRound)
        val gridIds = weekend.quali.grid.ifEmpty { state.drivers.map { it.id } }
        val cars = gridIds.mapIndexed { idx, id ->
            val d = state.driver(id)
            val team = state.team(d.teamId)
            val pu = state.powerUnits.first { it.driverId == id }
            val orders = weekend.playerOrders[id] ?: RivalAIStrategy.openingOrders(
                team.personality, circuit, weekend.weather, circuit.availableCompounds, rng,
            )
            RaceCarInput(d, team, pu, idx + 1, orders)
        }
        val setups = state.teams.associate { t ->
            t.id to if (t.id == state.playerTeamId) weekend.setup else CarSetup(discovered = 0.4)
        }
        return RaceInput(
            round = state.currentRound,
            circuit = circuit,
            weather = weekend.weather,
            cars = cars,
            setups = setups,
            playerTeamId = state.playerTeamId,
            trackEvolution = weekend.trackEvolution,
        )
    }

    private fun formDelta(position: Int, classified: Boolean): Double {
        if (!classified) return -2.5
        return when (position) {
            1 -> 3.0
            2, 3 -> 1.8
            in 4..6 -> 0.8
            in 7..10 -> 0.2
            else -> -0.6
        }
    }

    private fun now(): Long = System.currentTimeMillis()
}

fun CareerState.markDebriefDone(): CareerState =
    copy(weekend = weekend?.copy(phase = WeekendPhase.COMPLETE))
