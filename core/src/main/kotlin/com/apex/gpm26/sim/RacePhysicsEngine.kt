package com.apex.gpm26.sim

import com.apex.gpm26.model.AeroMode
import com.apex.gpm26.model.CarSetup
import com.apex.gpm26.model.CarStatus
import com.apex.gpm26.model.Circuit
import com.apex.gpm26.model.DnfCause
import com.apex.gpm26.model.DriverState
import com.apex.gpm26.model.EngineMode
import com.apex.gpm26.model.FlagState
import com.apex.gpm26.model.LiveCarSnapshot
import com.apex.gpm26.model.LiveRaceSnapshot
import com.apex.gpm26.model.PowerUnitState
import com.apex.gpm26.model.RaceOrders
import com.apex.gpm26.model.RaceResultRow
import com.apex.gpm26.model.TeamState
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.model.WeatherSnapshot
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

data class RaceCarInput(
    val driver: DriverState,
    val team: TeamState,
    val pu: PowerUnitState,
    val grid: Int,
    val orders: RaceOrders,
)

data class RaceInput(
    val round: Int,
    val circuit: Circuit,
    val weather: WeatherSnapshot,
    val cars: List<RaceCarInput>,
    val setups: Map<String, CarSetup>,
    val playerTeamId: String,
    val trackEvolution: Double,
    val ticksPerLap: Int = 60,
)

data class RaceOutcome(
    val results: List<RaceResultRow>,
    val finalSnapshot: LiveRaceSnapshot,
    val powerUnits: List<PowerUnitState>,
    val dryRace: Boolean,
    val messages: List<String>,
)

private class CarRt(
    val driver: DriverState,
    val team: TeamState,
    var pu: PowerUnitState,
    val grid: Int,
    var orders: RaceOrders,
    val setupPenalty: Double,
) {
    var lap = 0
    var dist = 0.0
    var time = 0.0
    var lastLap = 0.0
    var bestLap = Double.POSITIVE_INFINITY
    var lapStart = 0.0
    var tyre = orders.startCompound
    var tyreHealth = 100.0
    var tyreTemp = tyre.optimalTemp - 12.0
    var lapsOnTyre = 0.0
    var fuel = 108.0
    var battery = 80.0
    var status = CarStatus.RUNNING
    var pits = 0
    var pitTimer = 0.0
    var pitLane = false
    var mom = false
    var dnf = DnfCause.NONE
    var compounds = linkedSetOf(tyre.code)
    var finishedTime = 0.0
    var aero = AeroMode.Z_MODE
    var position = grid
    var gapAhead = 0.0
    var interval = 0.0
}

class RaceSession(
    val input: RaceInput,
    val rng: Random = Random(input.round * 997 + input.playerTeamId.hashCode()),
) {
    private val ticksPerLap = input.ticksPerLap.coerceIn(10, 60)
    private val cars = input.cars.sortedBy { it.grid }.map { src ->
        val setup = input.setups[src.team.id] ?: CarSetup()
        CarRt(src.driver, src.team, src.pu.copy(), src.grid, src.orders.copy(), setup.scoreFor(input.circuit))
    }
    private var weather = input.weather
    private var flag = FlagState.GREEN
    private var scLaps = 0
    private var scTimer = 0.0
    private var raceTime = 0.0
    private var finished = false
    private val messages = ArrayDeque<String>(24)
    private var maxWater = weather.waterLevel
    private var playerPittedLap = -1
    private var tickIndex = 0
    private var fastestDriver: String? = null
    private var fastestTime = Double.POSITIVE_INFINITY
    private val totalLaps = input.circuit.laps
    private val dt = input.circuit.refLapSeconds / ticksPerLap

    init {
        cars.forEachIndexed { i, c ->
            c.dist = -i * 0.012
            c.time = 0.0
        }
        note("Lights out at ${input.circuit.shortName}.")
    }

    fun snapshot(): LiveRaceSnapshot {
        val ordered = orderCars()
        val leadTime = ordered.firstOrNull { it.status != CarStatus.DNF && it.status != CarStatus.DSQ }?.let { raceDistance(it) } ?: 0.0
        val snaps = ordered.mapIndexed { idx, c ->
            val gap = if (idx == 0) 0.0 else (leadTime - raceDistance(c))
            val interval = if (idx == 0) 0.0 else (raceDistance(ordered[idx - 1]) - raceDistance(c))
            c.position = idx + 1
            c.gapAhead = gap
            c.interval = interval
            LiveCarSnapshot(
                driverId = c.driver.id,
                teamId = c.team.id,
                name = c.driver.name,
                number = c.driver.number,
                primary = c.team.primary,
                secondary = c.team.secondary,
                accent = c.team.accent,
                position = c.position,
                lap = c.lap.coerceAtLeast(0),
                lapDistance = c.dist.coerceIn(0.0, 1.0),
                gapAhead = gap,
                interval = interval,
                lastLap = c.lastLap,
                bestLap = if (c.bestLap.isFinite()) c.bestLap else 0.0,
                tyre = c.tyre,
                tyreHealth = c.tyreHealth,
                tyreTemp = c.tyreTemp,
                fuel = c.fuel,
                battery = c.battery,
                engineMode = c.orders.engineMode,
                aeroMode = c.aero,
                status = c.status,
                pits = c.pits,
                inPitMs = (c.pitTimer * 1000).toInt(),
                momActive = c.mom,
                dnfCause = c.dnf,
                lapsOnTyre = c.lapsOnTyre.toInt(),
                dryCompoundsUsed = c.compounds.count { TyreCompound.fromCode(it)?.isDry == true },
            )
        }
        val leadLap = ordered.firstOrNull { it.status == CarStatus.RUNNING || it.status == CarStatus.FINISHED }?.lap ?: 0
        return LiveRaceSnapshot(
            lap = leadLap.coerceAtLeast(1),
            totalLaps = totalLaps,
            raceTime = raceTime,
            flag = flag,
            safetyCarLaps = scLaps,
            cars = snaps,
            weather = weather,
            messages = messages.toList(),
            finished = finished,
            fastestLapDriverId = fastestDriver,
            fastestLapTime = if (fastestTime.isFinite()) fastestTime else 0.0,
        )
    }

    fun step(ticks: Int = 1): LiveRaceSnapshot {
        repeat(ticks) { if (!finished) oneTick() }
        return snapshot()
    }

    fun runToFinish(): RaceOutcome {
        while (!finished) oneTick()
        return outcome()
    }

    fun applyPlayerOrders(driverId: String, orders: RaceOrders) {
        cars.find { it.driver.id == driverId }?.let { it.orders = orders }
    }

    fun outcome(): RaceOutcome {
        val dry = maxWater < DynamicWeatherSystem.SLICK_MAX
        data class Draft(
            val car: CarRt,
            val compounds: List<String>,
            val finished: Boolean,
            val dnf: Boolean,
            val infringement: Boolean,
            val time: Double,
        )
        val drafts = orderCars().map { c ->
            val compounds = c.compounds.toList()
            val dryUsed = compounds.mapNotNull { TyreCompound.fromCode(it) }.filter { it.isDry }.distinct()
            val dnf = c.status == CarStatus.DNF
            val finished = !dnf && (c.status == CarStatus.FINISHED || c.lap >= totalLaps)
            val infringement = dry && dryUsed.size < 2 && finished
            val raw = if (c.finishedTime > 0) c.finishedTime else c.time
            Draft(c, compounds, finished, dnf, infringement, raw + if (infringement) 30.0 else 0.0)
        }
        val ranked = drafts.sortedWith(
            compareBy<Draft> { it.dnf }
                .thenBy { !it.finished }
                .thenBy { it.time },
        )
        val leaderTime = ranked.firstOrNull { it.finished }?.time ?: 0.0
        val results = ranked.mapIndexed { idx, d ->
            val pos = idx + 1
            val status = when {
                d.dnf -> CarStatus.DNF
                d.finished -> CarStatus.FINISHED
                else -> d.car.status
            }
            val pts = if (d.finished && pos in 1..10) Championship.pointsFor(pos) else 0
            val fl = Championship.fastestLapBonus(pos, d.car.driver.id == fastestDriver, d.finished)
            RaceResultRow(
                round = input.round,
                driverId = d.car.driver.id,
                teamId = d.car.team.id,
                position = pos,
                classified = d.finished,
                points = pts + fl,
                grid = d.car.grid,
                fastestLap = d.car.driver.id == fastestDriver,
                lapsCompleted = d.car.lap.coerceAtMost(totalLaps),
                totalTime = d.time,
                pitStops = d.car.pits,
                status = status,
                dnfCause = d.car.dnf,
                compoundsUsed = d.compounds,
                dsqReason = if (d.infringement) "30s penalty — only one dry compound" else null,
                bestLap = if (d.car.bestLap.isFinite()) d.car.bestLap else 0.0,
                gapToLeader = if (pos == 1) 0.0 else (d.time - leaderTime).coerceAtLeast(0.0),
            )
        }
        return RaceOutcome(results, snapshot(), cars.map { it.pu }, dry, messages.toList())
    }

    private fun oneTick() {
        tickIndex++
        raceTime += dt
        if (tickIndex % ticksPerLap == 0) {
            weather = DynamicWeatherSystem.step(weather, input.circuit, dt * ticksPerLap / 60.0, cars.count { it.status == CarStatus.RUNNING }, rng)
            maxWater = max(maxWater, weather.waterLevel)
        }
        if (flag == FlagState.SAFETY_CAR || flag == FlagState.VSC) {
            scTimer -= dt
            if (scTimer <= 0.0) {
                flag = FlagState.GREEN
                note("Track clear — green flag.")
            }
        }
        for (c in cars) {
            if (c.status == CarStatus.DNF || c.status == CarStatus.DSQ || c.status == CarStatus.FINISHED) continue
            if (c.team.id != input.playerTeamId) {
                val dryCompounds = c.compounds.mapNotNull { TyreCompound.fromCode(it) }.count { it.isDry }
                if (maxWater < DynamicWeatherSystem.SLICK_MAX && dryCompounds < 2 &&
                    c.lap == (totalLaps / 3).coerceAtLeast(8) && !c.orders.pitThisLap && c.status == CarStatus.RUNNING
                ) {
                    val alt = input.circuit.availableCompounds.firstOrNull { it != c.tyre } ?: c.tyre
                    c.orders = c.orders.copy(pitThisLap = true, pitCompound = alt)
                }
                c.orders = RivalAIStrategy.updateDuringRace(
                    current = c.orders,
                    personality = c.team.personality,
                    lap = c.lap,
                    totalLaps = totalLaps,
                    tyreHealth = c.tyreHealth,
                    cliff = c.tyre.cliff,
                    weather = weather,
                    available = input.circuit.availableCompounds,
                    flagSafetyCar = flag == FlagState.SAFETY_CAR,
                    playerJustPitted = playerPittedLap == c.lap,
                    battery = c.battery,
                    gapAhead = c.interval,
                    position = c.position,
                    rng = rng,
                )
            }
            stepCar(c)
        }
        overtakes()
        if (tickIndex % ticksPerLap == 0) incidents()
        if (cars.all { it.status == CarStatus.FINISHED || it.status == CarStatus.DNF || it.status == CarStatus.DSQ }) {
            finished = true
            note("Chequered flag.")
        }
    }

    private fun stepCar(c: CarRt) {
        if (c.status == CarStatus.PITTING) {
            c.pitTimer -= dt
            if (c.pitTimer <= 0) {
                c.status = CarStatus.RUNNING
                c.pitLane = false
                c.dist = 0.02
            }
            c.time += dt
            return
        }
        if (c.orders.pitThisLap && c.dist > 0.92 && c.status == CarStatus.RUNNING) {
            enterPit(c)
            return
        }
        val pace = currentLapTime(c)
        val progress = (input.circuit.refLapSeconds / pace) / ticksPerLap
        val scFactor = when (flag) {
            FlagState.SAFETY_CAR -> 0.38
            FlagState.VSC -> 0.62
            FlagState.RED -> 0.0
            FlagState.GREEN -> 1.0
        }
        c.aero = if (isStraight(c.dist) && flag == FlagState.GREEN) AeroMode.X_MODE else AeroMode.Z_MODE
        c.mom = c.orders.momRequested && PowerUnitModel.canUseMom(c.battery, c.interval)
        if (c.mom) c.battery = (c.battery - 4.5 * dt / input.circuit.refLapSeconds * 60).coerceAtLeast(0.0)
        c.dist += progress * scFactor
        c.time += dt
        val wear = TyreDegradationModel.wearPerLap(
            compound = c.tyre,
            abrasiveness = input.circuit.overtakeDifficulty,
            aggression = c.orders.aggression,
            thermalModifier = TyreDegradationModel.thermalModifier(c.tyre, c.tyreTemp),
            waterLevel = weather.waterLevel,
            conditionMismatch = TyreDegradationModel.conditionMismatch(c.tyre, weather.waterLevel),
        ) / ticksPerLap
        c.tyreHealth = (c.tyreHealth - wear).coerceAtLeast(0.0)
        c.tyreTemp = TyreDegradationModel.updateTemp(c.tyre, c.tyreTemp, weather.trackTemp, c.orders.aggression, weather.waterLevel, 1.0 / ticksPerLap)
        c.fuel = (c.fuel - (1.65 * (1.0 + c.orders.engineMode.fuelFlow)) / ticksPerLap).coerceAtLeast(0.0)
        if (c.dist >= 1.0) completeLap(c)
    }

    private fun completeLap(c: CarRt) {
        c.dist -= 1.0
        c.lap += 1
        c.lapsOnTyre += 1.0
        c.lastLap = c.time - c.lapStart
        c.lapStart = c.time
        if (c.lastLap > 5.0 && c.status == CarStatus.RUNNING) {
            if (c.lastLap < c.bestLap) c.bestLap = c.lastLap
            if (c.lastLap < fastestTime) {
                fastestTime = c.lastLap
                fastestDriver = c.driver.id
            }
        }
        val regen = if (c.orders.engineMode == EngineMode.LIFT_AND_COAST) 4.0 else 1.2
        c.battery = PowerUnitModel.batteryAfterLap(c.battery, c.orders.engineMode, regen)
        c.pu = c.pu.withWear(c.orders.engineMode, 1.0)
        if (c.lap >= totalLaps) {
            c.status = CarStatus.FINISHED
            c.finishedTime = c.time
            c.dist = 1.0
        }
        val dnfP = PowerUnitModel.dnfProbabilityPerLap(c.pu.minHealth)
        if (dnfP > 0 && rng.nextDouble() < dnfP) {
            retire(c, DnfCause.POWER_UNIT, "Power unit failure — ${c.driver.name}")
        }
        if (c.orders.pitThisLap && c.status == CarStatus.RUNNING) {
            // will pit at the end of this lap / next tick near pit entry
        }
    }

    private fun enterPit(c: CarRt) {
        val (outcome, stationary) = PitStopModel.roll(c.team.pit, c.team.facilities.pitCrew, rng)
        val compound = c.orders.pitCompound ?: nextPlayerCompound(c)
        c.tyre = compound
        c.tyreHealth = 100.0
        c.tyreTemp = compound.optimalTemp - 8.0
        c.lapsOnTyre = 0.0
        c.compounds += compound.code
        c.pits += 1
        c.orders = c.orders.copy(pitThisLap = false, pitCompound = null, startCompound = compound)
        c.status = CarStatus.PITTING
        c.pitTimer = PitStopModel.totalLoss(input.circuit.pitLaneLossSeconds, stationary)
        c.dist = 0.0
        if (c.team.id == input.playerTeamId) playerPittedLap = c.lap
        if (outcome != com.apex.gpm26.model.PitOutcome.CLEAN) {
            note("Slow stop ${c.driver.name} (${outcome.name.lowercase().replace('_', ' ')})")
        }
    }

    private fun nextPlayerCompound(c: CarRt): TyreCompound {
        val opt = DynamicWeatherSystem.optimalCompound(weather.waterLevel, input.circuit.availableCompounds)
        if (!opt.isDry) return opt
        val used = c.compounds.mapNotNull { TyreCompound.fromCode(it) }.filter { it.isDry }
        val unused = input.circuit.availableCompounds.filter { it !in used }
        return unused.maxByOrNull { it.grip } ?: opt
    }

    private fun currentLapTime(c: CarRt): Double {
        val circuit = input.circuit
        val driver = c.driver
        val team = c.team
        val wetBlend = (weather.waterLevel / 3.0).coerceIn(0.0, 1.0)
        val driverSkill = (driver.pace * (1.0 - wetBlend) + driver.wet * wetBlend) / 100.0
        val form = 1.0 + driver.form * 0.004
        val car = (team.aero + team.chassis + team.powerUnit) / 300.0
        val rd = 1.0 + (team.rd.aeroLevel + team.rd.chassisLevel + team.rd.powertrainLevel) * 0.0018
        val durability = 1.0 + team.rd.durabilityLevel * 0.0004
        val puMul = PowerUnitModel.powerMultiplier(c.pu.minHealth, c.orders.engineMode)
        val grip = TyreDegradationModel.gripFactor(c.tyre, c.tyreHealth, weather.waterLevel, c.tyreTemp, c.lapsOnTyre)
        val paceLoss = TyreDegradationModel.paceLossSeconds(c.tyreHealth, c.tyre.cliff)
        val fuelDrag = c.fuel * 0.028
        val setup = c.setupPenalty * 1.6
        val evo = -input.trackEvolution * 0.35
        val aero = if (c.aero == AeroMode.X_MODE) -0.18 else 0.05
        val mom = if (c.mom) -0.22 else 0.0
        val consistency = (1.0 - driver.experience / 100.0) * (rng.nextDouble() - 0.5) * 0.35
        val smoothWear = (50 - driver.smoothness) * 0.004
        val base = circuit.refLapSeconds
        val performance = (driverSkill * 0.55 + car * 0.45) * rd * form
        val target = base * (1.08 - performance * 0.16) / (puMul * 0.25 + 0.75) / (grip * 0.35 + 0.65)
        return (target + paceLoss + fuelDrag + setup + evo + aero + mom + consistency + smoothWear)
            .coerceAtLeast(base * 0.88)
    }

    private fun overtakes() {
        if (flag != FlagState.GREEN) return
        val running = cars.filter { it.status == CarStatus.RUNNING }.sortedByDescending { raceDistance(it) }
        for (i in 1 until running.size) {
            val atk = running[i]
            val def = running[i - 1]
            val gap = raceDistance(def) - raceDistance(atk)
            val gapSec = gap * input.circuit.refLapSeconds
            atk.interval = gapSec
            if (!atk.orders.allowsPassOn(def.team.id, atk.team.id)) continue
            if (gapSec > 1.15 || gapSec < 0.02) continue
            val atkPace = currentLapTime(atk)
            val defPace = currentLapTime(def)
            val delta = defPace - atkPace
            val defend = def.driver.raceCraft / 100.0 * 0.15
            if (OvertakeModel.attempt(delta - defend, input.circuit, atk.aero, def.aero, atk.mom, weather.waterLevel, rng)) {
                val tmp = atk.dist
                atk.dist = def.dist + 0.002
                def.dist = tmp - 0.001
                if (atk.position <= 8) note("${atk.driver.name} passes ${def.driver.name}")
            }
        }
    }

    private fun incidents() {
        if (flag != FlagState.GREEN) return
        for (c in cars) {
            if (c.status != CarStatus.RUNNING) continue
            val wetRisk = 0.0025 * weather.waterLevel
            val agg = (c.orders.aggression - 50) * 0.00008
            val smooth = (100 - c.driver.smoothness) * 0.00005
            val street = if (input.circuit.isStreet) 0.0035 else 0.0012
            val p = (0.0018 + wetRisk + agg + smooth + street).coerceAtMost(0.025)
            if (rng.nextDouble() < p) {
                val crash = rng.nextDouble() < 0.12 + weather.waterLevel * 0.03
                if (crash) {
                    retire(c, DnfCause.COLLISION, "Incident — ${c.driver.name} is out")
                    deploySafety(true)
                } else {
                    c.time += 4.0 + rng.nextDouble() * 6.0
                    note("${c.driver.name} runs wide")
                    if (rng.nextDouble() < 0.35) deploySafety(false)
                }
            }
        }
    }

    private fun deploySafety(full: Boolean) {
        if (flag != FlagState.GREEN) return
        flag = if (full) FlagState.SAFETY_CAR else FlagState.VSC
        scTimer = if (full) input.circuit.refLapSeconds * 4.5 else input.circuit.refLapSeconds * 2.2
        if (full) scLaps += 4
        note(if (full) "Safety car deployed" else "Virtual safety car")
    }

    private fun retire(c: CarRt, cause: DnfCause, msg: String) {
        c.status = CarStatus.DNF
        c.dnf = cause
        note(msg)
    }

    private fun raceDistance(c: CarRt): Double = c.lap + c.dist.coerceIn(0.0, 1.0)

    private fun orderCars(): List<CarRt> =
        cars.sortedWith(
            compareBy<CarRt> { it.status == CarStatus.DNF || it.status == CarStatus.DSQ }
                .thenByDescending { raceDistance(it) }
                .thenBy { it.time },
        )

    private fun isStraight(dist: Double): Boolean {
        val x = dist - dist.toInt()
        return (x < 0.07) || (x in 0.48..0.56) || (x in 0.78..0.84)
    }

    private fun note(msg: String) {
        if (messages.size >= 18) messages.removeFirst()
        messages.addLast(msg)
    }
}

object RacePhysicsEngine {
    fun simulate(input: RaceInput, rng: Random = Random(input.round * 31 + 7)): RaceOutcome =
        RaceSession(input, rng).runToFinish()
}

object Championship {
    private val TABLE = intArrayOf(25, 18, 15, 12, 10, 8, 6, 4, 2, 1)

    fun pointsFor(position: Int): Int =
        if (position in 1..10) TABLE[position - 1] else 0

    /** One extra point when the fastest lap is set by a car that finishes in the top ten. */
    fun fastestLapBonus(position: Int, hasFastestLap: Boolean, classified: Boolean): Int =
        if (hasFastestLap && classified && position in 1..10) 1 else 0
}

fun LiveRaceSnapshot.toResultRows(round: Int): List<RaceResultRow> =
    cars.sortedBy { it.position }.map { car ->
        RaceResultRow(
            round = round,
            driverId = car.driverId,
            teamId = car.teamId,
            position = car.position,
            classified = car.status == CarStatus.FINISHED || car.status == CarStatus.RUNNING,
            points = run {
                val classified = car.status != CarStatus.DNF && car.status != CarStatus.DSQ
                val base = if (classified) Championship.pointsFor(car.position) else 0
                base + Championship.fastestLapBonus(car.position, car.driverId == fastestLapDriverId, classified)
            },
            grid = car.position,
            fastestLap = car.driverId == fastestLapDriverId,
            lapsCompleted = car.lap,
            totalTime = if (car.lastLap > 0) raceTime else 0.0,
            pitStops = car.pits,
            status = car.status,
            dnfCause = car.dnfCause,
            compoundsUsed = listOf(car.tyre.code),
            bestLap = car.bestLap,
            gapToLeader = car.gapAhead,
        )
    }
