package com.apex.gpm26.model

import kotlinx.serialization.Serializable

@Serializable
data class TeamTemplate(
    val id: String,
    val name: String,
    val country: String,
    val primary: String,
    val secondary: String,
    val accent: String,
    val budget: Long,
    val hq: Int,
    val aero: Int,
    val chassis: Int,
    val powerUnit: Int,
    val pit: Int,
    val personality: AiPersonality,
    val goal: AiGoal,
)

@Serializable
data class DriverTemplate(
    val id: String,
    val name: String,
    val teamId: String,
    val country: String,
    val pace: Int,
    val raceCraft: Int,
    val smoothness: Int,
    val wet: Int,
    val experience: Int,
    val value: Long,
    val number: Int,
)

@Serializable
data class Circuit(
    val round: Int,
    val id: String,
    val name: String,
    val shortName: String,
    val country: String,
    val laps: Int,
    val lengthKm: Double,
    val overtakeDifficulty: Int,
    val grip: Int,
    val pitLoss: Int,
    val rainChance: Int,
    val tyreFrom: Int,
    val tyreTo: Int,
    val drainage: Double,
    val refLapSeconds: Double,
    val trackTempBase: Double,
    val isStreet: Boolean,
    val sprint: Boolean = false,
    val outline: List<TrackPoint> = emptyList(),
) {
    val availableCompounds: List<TyreCompound>
        get() = TyreCompound.dryRange(tyreFrom, tyreTo)

    val pitLaneLossSeconds: Double
        get() = 16.0 + pitLoss * 2.4
}

@Serializable
data class TeamState(
    val id: String,
    val name: String,
    val country: String,
    val primary: String,
    val secondary: String,
    val accent: String,
    val budget: Long,
    val hqLevel: Int,
    val aero: Int,
    val chassis: Int,
    val powerUnit: Int,
    val pit: Int,
    val personality: AiPersonality,
    val goal: AiGoal,
    val constructorPoints: Int = 0,
    val wins: Int = 0,
    val podiums: Int = 0,
    val rd: RdState = RdState(),
    val facilities: FacilityMap = FacilityMap(),
    val sponsors: List<SponsorContract> = emptyList(),
    val morale: Int = 70,
)

@Serializable
data class RdState(
    val aeroLevel: Int = 1,
    val chassisLevel: Int = 1,
    val powertrainLevel: Int = 1,
    val durabilityLevel: Int = 1,
    val aeroProgress: Double = 0.0,
    val chassisProgress: Double = 0.0,
    val powertrainProgress: Double = 0.0,
    val durabilityProgress: Double = 0.0,
    val focus: RdDepartment = RdDepartment.AERODYNAMICS,
)

@Serializable
data class FacilityMap(
    val hq: Int = 3,
    val pitCrew: Int = 3,
    val windTunnel: Int = 3,
    val simulator: Int = 3,
)

@Serializable
data class SponsorContract(
    val id: String,
    val name: String,
    val slot: Int,
    val perRace: Long,
    val podiumBonus: Long,
    val winBonus: Long,
    val remainingRaces: Int,
)

@Serializable
data class DriverState(
    val id: String,
    val name: String,
    val teamId: String,
    val country: String,
    val pace: Int,
    val raceCraft: Int,
    val smoothness: Int,
    val wet: Int,
    val experience: Int,
    val value: Long,
    val number: Int,
    val salary: Long,
    val contractYears: Int,
    val points: Int = 0,
    val wins: Int = 0,
    val podiums: Int = 0,
    val dnfs: Int = 0,
    val form: Double = 0.0,
    val morale: Int = 70,
    val wantsOut: Boolean = false,
)

@Serializable
data class PowerUnitState(
    val id: String,
    val teamId: String,
    val driverId: String,
    val iceHealth: Double = 100.0,
    val turboHealth: Double = 100.0,
    val mguKHealth: Double = 100.0,
    val esHealth: Double = 100.0,
    val iceCount: Int = 1,
    val turboCount: Int = 1,
    val mguKCount: Int = 1,
    val esCount: Int = 1,
    val pendingGridPenalty: Int = 0,
) {
    val minHealth: Double get() = minOf(iceHealth, turboHealth, mguKHealth, esHealth)

    fun withWear(mode: EngineMode, laps: Double): PowerUnitState {
        val w = mode.iceWear * laps * 0.22
        return copy(
            iceHealth = (iceHealth - w).coerceAtLeast(0.0),
            turboHealth = (turboHealth - w * 0.85).coerceAtLeast(0.0),
            mguKHealth = (mguKHealth - w * 0.7).coerceAtLeast(0.0),
            esHealth = (esHealth - w * 0.45).coerceAtLeast(0.0),
        )
    }
}

@Serializable
data class RoundState(
    val round: Int,
    val circuitId: String,
    val completed: Boolean = false,
    val playerPosition1: Int? = null,
    val playerPosition2: Int? = null,
)

@Serializable
data class RaceResultRow(
    val round: Int,
    val driverId: String,
    val teamId: String,
    val position: Int,
    val classified: Boolean,
    val points: Int,
    val grid: Int,
    val fastestLap: Boolean,
    val lapsCompleted: Int,
    val totalTime: Double,
    val pitStops: Int,
    val status: CarStatus,
    val dnfCause: DnfCause,
    val compoundsUsed: List<String>,
    val dsqReason: String? = null,
    val bestLap: Double = 0.0,
    val gapToLeader: Double = 0.0,
)

@Serializable
data class DebriefPack(
    val round: Int,
    val circuitId: String,
    val results: List<RaceResultRow>,
    val snapshot: LiveRaceSnapshot? = null,
)

@Serializable
data class WeekendState(
    val round: Int,
    val phase: WeekendPhase = WeekendPhase.PADDOCK,
    val weather: WeatherSnapshot = WeatherSnapshot(),
    val trackEvolution: Double = 0.0,
    val setup: CarSetup = CarSetup(),
    val parcFerme: Boolean = false,
    val practice: PracticeState = PracticeState(),
    val quali: QualiState = QualiState(),
    val race: LiveRaceSnapshot? = null,
    val raceResults: List<RaceResultRow> = emptyList(),
    val playerOrders: Map<String, RaceOrders> = emptyMap(),
)

@Serializable
data class CarSetup(
    val wing: Int = 50,
    val rideHeight: Int = 50,
    val brakeBalance: Int = 52,
    val diff: Int = 50,
    val discovered: Double = 0.0,
) {
    fun scoreFor(circuit: Circuit): Double {
        val targetWing = if (circuit.isStreet) 72 else 38 + circuit.grip * 4
        val targetRide = if (circuit.isStreet) 62 else 44
        val wingErr = kotlin.math.abs(wing - targetWing) / 100.0
        val rideErr = kotlin.math.abs(rideHeight - targetRide) / 100.0
        val knowledge = discovered.coerceIn(0.0, 1.0)
        val mismatch = (wingErr + rideErr) * (1.0 - knowledge * 0.7)
        return mismatch
    }
}

@Serializable
data class PracticeState(
    val fp1Complete: Boolean = false,
    val fp2Complete: Boolean = false,
    val fp3Complete: Boolean = false,
    val tyreKnowledge: Double = 0.0,
    val notes: List<String> = emptyList(),
)

@Serializable
data class QualiState(
    val q1: List<QualiLap> = emptyList(),
    val q2: List<QualiLap> = emptyList(),
    val q3: List<QualiLap> = emptyList(),
    val eliminatedQ1: List<String> = emptyList(),
    val eliminatedQ2: List<String> = emptyList(),
    val grid: List<String> = emptyList(),
    val session: SessionType = SessionType.Q1,
)

@Serializable
data class QualiLap(
    val driverId: String,
    val time: Double,
    val compound: TyreCompound,
    val valid: Boolean = true,
)

@Serializable
data class RaceOrders(
    val engineMode: EngineMode = EngineMode.BALANCED,
    val aggression: Int = 50,
    val startCompound: TyreCompound = TyreCompound.C3,
    val pitThisLap: Boolean = false,
    val pitCompound: TyreCompound? = null,
    val momRequested: Boolean = false,
    val preferUndercut: Boolean = false,
    /** Do not pass the other car from this team. */
    val holdStation: Boolean = false,
) {
    fun allowsPassOn(defenderTeamId: String, attackerTeamId: String): Boolean =
        !(holdStation && defenderTeamId == attackerTeamId)
}

@Serializable
data class WeatherSnapshot(
    val trackTemp: Double = 32.0,
    val airTemp: Double = 24.0,
    val rainIntensity: Double = 0.0,
    val waterLevel: Double = 0.0,
    val humidity: Double = 0.45,
    val forecast: List<WeatherSample> = emptyList(),
) {
    val optimalTyre: TyreCompound
        get() = when {
            waterLevel > 2.4 -> TyreCompound.WET
            waterLevel >= 0.8 -> TyreCompound.INTERMEDIATE
            else -> TyreCompound.C3
        }
}

@Serializable
data class WeatherSample(
    val lap: Int,
    val rainIntensity: Double,
    val waterLevel: Double,
    val trackTemp: Double,
)

@Serializable
data class LiveCarSnapshot(
    val driverId: String,
    val teamId: String,
    val name: String,
    val number: Int,
    val primary: String,
    val secondary: String = "#C0C0C0",
    val accent: String = "#FFFFFF",
    val position: Int,
    val lap: Int,
    val lapDistance: Double,
    val gapAhead: Double,
    val interval: Double,
    val lastLap: Double,
    val bestLap: Double,
    val tyre: TyreCompound,
    val tyreHealth: Double,
    val tyreTemp: Double,
    val fuel: Double,
    val battery: Double,
    val engineMode: EngineMode,
    val aeroMode: AeroMode,
    val status: CarStatus,
    val pits: Int,
    val inPitMs: Int = 0,
    val momActive: Boolean = false,
    val dnfCause: DnfCause = DnfCause.NONE,
    val lapsOnTyre: Int = 0,
    val dryCompoundsUsed: Int = 1,
)

@Serializable
data class LiveRaceSnapshot(
    val lap: Int,
    val totalLaps: Int,
    val raceTime: Double,
    val flag: FlagState,
    val safetyCarLaps: Int,
    val cars: List<LiveCarSnapshot>,
    val weather: WeatherSnapshot,
    val messages: List<String> = emptyList(),
    val finished: Boolean = false,
    val fastestLapDriverId: String? = null,
    val fastestLapTime: Double = Double.POSITIVE_INFINITY,
)

@Serializable
data class CareerState(
    val careerId: String,
    val seasonYear: Int = 2026,
    val currentRound: Int = 1,
    val playerTeamId: String,
    val teams: List<TeamState>,
    val drivers: List<DriverState>,
    val powerUnits: List<PowerUnitState>,
    val calendar: List<RoundState>,
    val results: List<RaceResultRow> = emptyList(),
    val weekend: WeekendState? = null,
    val freeAgents: List<DriverState> = emptyList(),
    val createdAt: Long,
    val lastSavedAt: Long,
    val disclaimerAccepted: Boolean = false,
    val tutorialCompleted: Boolean = false,
    val lastDebrief: DebriefPack? = null,
    val reduceMotion: Boolean = false,
    val haptics: Boolean = true,
    val notifications: Boolean = false,
    val raceSpeed: Int = 4,
) {
    fun playerTeam(): TeamState = teams.first { it.id == playerTeamId }
    fun team(id: String): TeamState = teams.first { it.id == id }
    fun teamOrNull(id: String): TeamState? = teams.firstOrNull { it.id == id }
    fun driver(id: String): DriverState = drivers.first { it.id == id }
    fun driverOrNull(id: String): DriverState? = drivers.firstOrNull { it.id == id }

    fun debriefSnapshot(): LiveRaceSnapshot? =
        weekend?.race ?: lastDebrief?.snapshot
    fun driversOf(teamId: String): List<DriverState> = drivers.filter { it.teamId == teamId }
    fun currentCircuit(): Circuit = com.apex.gpm26.seed.SeedData.circuit(currentRound)
    fun replaceTeam(updated: TeamState): CareerState =
        copy(teams = teams.map { if (it.id == updated.id) updated else it })
    fun replaceDriver(updated: DriverState): CareerState =
        copy(drivers = drivers.map { if (it.id == updated.id) updated else it })
    fun replacePu(updated: PowerUnitState): CareerState =
        copy(powerUnits = powerUnits.map { if (it.id == updated.id) updated else it })
}

@Serializable
data class MarketOffer(
    val driverId: String,
    val salary: Long,
    val years: Int,
    val signingBonus: Long,
    val fromTeamId: String,
)

@Serializable
data class NegotiationResult(
    val accepted: Boolean,
    val message: String,
    val counterSalary: Long? = null,
)
