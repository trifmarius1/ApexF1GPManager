package com.apex.gpm26.sim

import com.apex.gpm26.model.CarStatus
import com.apex.gpm26.model.Circuit
import com.apex.gpm26.model.FlagState
import com.apex.gpm26.model.LiveCarSnapshot
import com.apex.gpm26.model.LiveRaceSnapshot
import com.apex.gpm26.model.TyreCompound

/**
 * One call for the car the player is running.
 *
 * The order matches how a pit wall actually prioritises a lap: a yellow
 * flag first, then the dry-tyre rule, then undercut or overcut, then
 * overtake energy, then the late fastest-lap point.
 */
enum class CallKind {
    SAFETY_WINDOW,
    COMPOUND_RULE,
    UNDERCUT,
    OVERCUT,
    MOM,
    FASTEST_LAP,
    HOLD,
}

data class EngineerCall(
    val kind: CallKind,
    val headline: String,
    val detail: String,
    val suggestPit: Boolean,
    val suggestCompound: TyreCompound?,
)

object RaceEngineer {

    fun advise(car: LiveCarSnapshot, snap: LiveRaceSnapshot, circuit: Circuit): EngineerCall {
        val lapsLeft = (snap.totalLaps - car.lap).coerceAtLeast(0)
        if (car.status == CarStatus.DNF || car.status == CarStatus.DSQ || car.status == CarStatus.FINISHED) {
            return hold(car, "Car is ${car.status.name.lowercase()}. Leave the call.")
        }
        if (car.status == CarStatus.PITTING) {
            return hold(car, "Stop is already underway.")
        }
        val ahead = snap.cars.firstOrNull { it.position == car.position - 1 }
        val behind = snap.cars.firstOrNull { it.position == car.position + 1 }
        val dryRace = snap.weather.waterLevel < DynamicWeatherSystem.SLICK_MAX
        val compound = pitCompound(car, circuit, snap.weather.waterLevel)

        if ((snap.flag == FlagState.SAFETY_CAR || snap.flag == FlagState.VSC) && lapsLeft > 5 && car.tyreHealth < 82.0) {
            val name = if (snap.flag == FlagState.SAFETY_CAR) "Safety car" else "Virtual safety car"
            return EngineerCall(
                kind = CallKind.SAFETY_WINDOW,
                headline = "$name window — box",
                detail = "The pack is bunched, so the pit loss of ${circuit.pitLaneLossSeconds.toInt()}s is covered. Fit ${compound.label}.",
                suggestPit = true,
                suggestCompound = compound,
            )
        }

        if (dryRace && car.dryCompoundsUsed < 2 && lapsLeft <= snap.totalLaps / 2) {
            return EngineerCall(
                kind = CallKind.COMPOUND_RULE,
                headline = "One dry tyre — 30 seconds",
                detail = "A dry race still needs two different dry compounds. Finish like this and the car takes a 30s penalty. ${compound.label} clears it.",
                suggestPit = lapsLeft > 2,
                suggestCompound = compound,
            )
        }

        val ownLoss = TyreDegradationModel.paceLossSeconds(car.tyreHealth, car.tyre.cliff)
        val undercutReach = (ownLoss + 0.55).coerceIn(0.45, 2.4) * 3.0
        if (snap.flag == FlagState.GREEN && ahead != null && lapsLeft > 8 &&
            car.tyreHealth < 58.0 && car.interval in 0.3..undercutReach
        ) {
            return EngineerCall(
                kind = CallKind.UNDERCUT,
                headline = "Undercut ${ahead.name.substringAfterLast(' ')}",
                detail = "Gap ${"%.1f".format(car.interval)}s. A fresh tyre is worth about ${"%.1f".format(undercutReach)}s before they stop. Box for ${compound.label}.",
                suggestPit = true,
                suggestCompound = compound,
            )
        }

        if (snap.flag == FlagState.GREEN && behind != null && lapsLeft > 8 &&
            car.tyreHealth > behind.tyreHealth + 12.0 && behind.interval < 2.4
        ) {
            return EngineerCall(
                kind = CallKind.OVERCUT,
                headline = "Stay out — overcut",
                detail = "${behind.name.substringAfterLast(' ')} is ${"%.1f".format(behind.interval)}s behind on an older tyre. Pitting now hands them the undercut.",
                suggestPit = false,
                suggestCompound = null,
            )
        }

        if (PowerUnitModel.canUseMom(car.battery, car.interval) && car.position > 1) {
            return EngineerCall(
                kind = CallKind.MOM,
                headline = "Override is legal",
                detail = "Battery ${car.battery.toInt()}% and the gap is ${"%.1f".format(car.interval)}s. Manual Override is only available inside 1.0s with more than 20% battery.",
                suggestPit = false,
                suggestCompound = null,
            )
        }

        val hasLap = snap.fastestLapDriverId == car.driverId
        if (!hasLap && car.position in 1..10 && lapsLeft in 1..8 && car.tyreHealth > 28.0 && snap.flag == FlagState.GREEN) {
            return EngineerCall(
                kind = CallKind.FASTEST_LAP,
                headline = "A point is available",
                detail = "Fastest lap pays 1 point, but only if the car finishes in the top ten. Push only if the place is safe.",
                suggestPit = false,
                suggestCompound = null,
            )
        }

        val gap = if (car.position == 1) "leading" else "gap ${"%.1f".format(car.interval)}s"
        return EngineerCall(
            kind = CallKind.HOLD,
            headline = "Hold the stint",
            detail = "$gap · ${car.tyre.label} ${car.lapsOnTyre} laps · life ${car.tyreHealth.toInt()}% · battery ${car.battery.toInt()}%.",
            suggestPit = false,
            suggestCompound = null,
        )
    }

    fun pitCompound(car: LiveCarSnapshot, circuit: Circuit, water: Double): TyreCompound {
        val opt = DynamicWeatherSystem.optimalCompound(water, circuit.availableCompounds)
        if (!opt.isDry) return opt
        if (car.dryCompoundsUsed < 2) {
            return circuit.availableCompounds.firstOrNull { it.isDry && it != car.tyre } ?: opt
        }
        return circuit.availableCompounds.filter { it.isDry }.minByOrNull { it.baseWear } ?: opt
    }

    private fun hold(car: LiveCarSnapshot, detail: String) = EngineerCall(
        kind = CallKind.HOLD,
        headline = car.name.substringAfterLast(' '),
        detail = detail,
        suggestPit = false,
        suggestCompound = null,
    )
}
