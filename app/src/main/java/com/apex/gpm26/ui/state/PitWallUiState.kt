package com.apex.gpm26.ui.state

import com.apex.gpm26.model.AeroMode
import com.apex.gpm26.model.EngineMode
import com.apex.gpm26.model.FlagState
import com.apex.gpm26.model.LiveCarSnapshot
import com.apex.gpm26.model.LiveRaceSnapshot
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.util.Format
import com.apex.gpm26.visual.F1Car2026Spec

data class PitWallHeaderState(
    val lapText: String,
    val flagLabel: String,
    val flag: FlagState,
    val trackTempLabel: String,
    val rainLabel: String,
    val isWet: Boolean,
    val leaderName: String,
)

data class PitWallDriverRowState(
    val driverId: String,
    val teamId: String,
    val position: Int,
    val number: Int,
    val shortName: String,
    val intervalLabel: String,
    val tyreCode: String,
    val pirelliLetter: String,
    val tyreAgeLaps: Int,
    val tyreHealthPct: Float,
    val batteryPct: Float,
    val aeroBadge: String,
    val overrideActive: Boolean,
    val isPlayerTeam: Boolean,
    val isFastestLap: Boolean,
    val primaryHex: String,
    val compound: TyreCompound,
)

object PitWallTelemetryMapper {

    fun mapHeader(snap: LiveRaceSnapshot): PitWallHeaderState {
        val leader = snap.cars.minByOrNull { it.position }?.name?.substringAfterLast(' ') ?: "—"
        val isWet = snap.weather.waterLevel >= 0.8 || snap.weather.rainIntensity > 0.15
        val flagLabel = when (snap.flag) {
            FlagState.GREEN -> "GREEN FLAG"
            FlagState.VSC -> "VIRTUAL SC"
            FlagState.SAFETY_CAR -> "SAFETY CAR"
            FlagState.RED -> "RED FLAG"
        }
        val rainLabel = when {
            snap.weather.waterLevel > 2.4 -> "HEAVY WET"
            snap.weather.waterLevel >= 0.8 -> "DAMP / INTER"
            snap.weather.rainIntensity > 0.15 -> "LIGHT RAIN"
            else -> "DRY TRACK"
        }
        return PitWallHeaderState(
            lapText = "LAP ${snap.lap}/${snap.totalLaps}",
            flagLabel = flagLabel,
            flag = snap.flag,
            trackTempLabel = "${snap.weather.trackTemp.toInt()}°C",
            rainLabel = rainLabel,
            isWet = isWet,
            leaderName = leader,
        )
    }

    fun mapTimingRows(
        snap: LiveRaceSnapshot,
        playerTeamId: String?,
    ): List<PitWallDriverRowState> = snap.cars
        .sortedBy { it.position }
        .map { car -> mapRow(car, playerTeamId, snap.fastestLapDriverId) }

    fun mapRow(
        car: LiveCarSnapshot,
        playerTeamId: String?,
        fastestLapDriverId: String?,
    ): PitWallDriverRowState = PitWallDriverRowState(
        driverId = car.driverId,
        teamId = car.teamId,
        position = car.position,
        number = car.number,
        shortName = car.name.substringAfterLast(' ').uppercase(),
        intervalLabel = if (car.position == 1) "LEADER" else Format.gap(car.interval),
        tyreCode = car.tyre.code,
        pirelliLetter = F1Car2026Spec.pirelliLetter(car.tyre),
        tyreAgeLaps = car.lapsOnTyre,
        tyreHealthPct = (car.tyreHealth / 100.0).toFloat().coerceIn(0f, 1f),
        batteryPct = (car.battery / 100.0).toFloat().coerceIn(0f, 1f),
        aeroBadge = if (car.aeroMode == AeroMode.X_MODE) "X" else "Z",
        overrideActive = car.momActive || car.engineMode == EngineMode.QUALY_OVERRIDE,
        isPlayerTeam = car.teamId == playerTeamId,
        isFastestLap = car.driverId == fastestLapDriverId,
        primaryHex = car.primary,
        compound = car.tyre,
    )
}
