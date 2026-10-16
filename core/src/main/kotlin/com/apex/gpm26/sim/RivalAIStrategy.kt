package com.apex.gpm26.sim

import com.apex.gpm26.model.AiPersonality
import com.apex.gpm26.model.Circuit
import com.apex.gpm26.model.EngineMode
import com.apex.gpm26.model.RaceOrders
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.model.WeatherSnapshot
import kotlin.random.Random

/**
 * Rival AI: Aggressive / Conservative / Opportunistic / Technical.
 * Reacts to weather, safety cars and player pit calls. Occasional special events.
 */
object RivalAIStrategy {

    fun openingOrders(
        personality: AiPersonality,
        circuit: Circuit,
        weather: WeatherSnapshot,
        available: List<TyreCompound>,
        rng: Random,
    ): RaceOrders {
        val water = weather.waterLevel
        val start = DynamicWeatherSystem.optimalCompound(water, available)
        val aggression = when (personality) {
            AiPersonality.AGGRESSIVE -> 62 + rng.nextInt(12)
            AiPersonality.CONSERVATIVE -> 38 + rng.nextInt(10)
            AiPersonality.OPPORTUNISTIC -> 50 + rng.nextInt(14) - 4
            AiPersonality.TECHNICAL -> 48 + rng.nextInt(8)
        }
        val mode = when {
            water > 1.5 -> EngineMode.LIFT_AND_COAST
            personality == AiPersonality.AGGRESSIVE -> EngineMode.ATTACK
            personality == AiPersonality.CONSERVATIVE -> EngineMode.LIFT_AND_COAST
            else -> EngineMode.BALANCED
        }
        return RaceOrders(
            engineMode = mode,
            aggression = aggression.coerceIn(20, 85),
            startCompound = start,
            preferUndercut = personality == AiPersonality.OPPORTUNISTIC || personality == AiPersonality.AGGRESSIVE,
        )
    }

    fun updateDuringRace(
        current: RaceOrders,
        personality: AiPersonality,
        lap: Int,
        totalLaps: Int,
        tyreHealth: Double,
        cliff: Double,
        weather: WeatherSnapshot,
        available: List<TyreCompound>,
        flagSafetyCar: Boolean,
        playerJustPitted: Boolean,
        battery: Double,
        gapAhead: Double,
        position: Int,
        rng: Random,
    ): RaceOrders {
        var orders = current
        val remaining = totalLaps - lap
        val wantPit = tyreHealth < cliff + 6.0 ||
            (flagSafetyCar && tyreHealth < 78.0 && remaining > 8) ||
            (playerJustPitted && current.preferUndercut && tyreHealth < 70.0 && remaining > 12) ||
            tyreWrongForWeather(current.startCompound, weather.waterLevel)

        if (wantPit && !current.pitThisLap && remaining > 3) {
            val next = nextCompound(current.startCompound, weather, available, remaining, personality)
            orders = orders.copy(pitThisLap = true, pitCompound = next)
        }

        val mode = when {
            weather.waterLevel > 2.0 -> EngineMode.LIFT_AND_COAST
            remaining <= 5 && position <= 8 && personality != AiPersonality.CONSERVATIVE -> EngineMode.ATTACK
            battery < 18 -> EngineMode.LIFT_AND_COAST
            personality == AiPersonality.TECHNICAL && tyreHealth < 50 -> EngineMode.BALANCED
            else -> orders.engineMode
        }
        val mom = gapAhead in 0.12..1.0 && battery > 22 && personality != AiPersonality.CONSERVATIVE
        val special = rng.nextDouble() < 0.004
        val aggression = when {
            special && personality == AiPersonality.AGGRESSIVE -> 88
            special && personality == AiPersonality.CONSERVATIVE -> 28
            else -> orders.aggression
        }
        return orders.copy(
            engineMode = mode,
            momRequested = mom,
            aggression = aggression,
        )
    }

    fun qualiCompound(available: List<TyreCompound>, sessionPush: Boolean): TyreCompound {
        val dry = available.filter { it.isDry }
        return if (sessionPush) dry.maxBy { it.grip } else dry.minBy { it.grip }
    }

    private fun tyreWrongForWeather(tyre: TyreCompound, water: Double): Boolean {
        val mismatch = TyreDegradationModel.conditionMismatch(tyre, water)
        return mismatch > 0.5
    }

    private fun nextCompound(
        current: TyreCompound,
        weather: WeatherSnapshot,
        available: List<TyreCompound>,
        remaining: Int,
        personality: AiPersonality,
    ): TyreCompound {
        val opt = DynamicWeatherSystem.optimalCompound(weather.waterLevel, available)
        if (!opt.isDry) return opt
        val dry = available.filter { it.isDry }
        val pool = dry.filter { it != current }.ifEmpty { dry }
        val offset = when (personality) {
            AiPersonality.AGGRESSIVE -> 1
            AiPersonality.CONSERVATIVE -> -1
            else -> 0
        }
        return pool.minBy { kotlin.math.abs(it.baseWear * remaining - (42.0 - offset * 8)) }
            .let { if (remaining < 12) pool.maxBy { c -> c.grip } else it }
    }
}
