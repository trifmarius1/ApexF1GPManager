package com.apex.gpm26.sim

import com.apex.gpm26.model.Circuit
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.model.WeatherSample
import com.apex.gpm26.model.WeatherSnapshot
import kotlin.math.max
import kotlin.random.Random

/**
 * Spec §4.2:
 * WaterLevel_t+1 = max(0, WaterLevel_t + (RainIntensity_t * Dt)
 *   - (DrainageCoeff * TrackTemp * Dt)
 *   - DispersalByCars_t)
 *
 * Thresholds:
 *  < 0.8 mm  → slicks optimal
 *  0.8–2.4 mm → intermediates
 *  > 2.4 mm  → full wets
 */
object DynamicWeatherSystem {

    const val SLICK_MAX = 0.8
    const val INTER_MAX = 2.4

    fun seedWeekend(circuit: Circuit, rng: Random): WeatherSnapshot {
        val rains = rng.nextDouble() * 100.0 < circuit.rainChance
        val air = circuit.trackTempBase - 8.0 + rng.nextDouble() * 4.0
        val track = circuit.trackTempBase + rng.nextDouble() * 6.0 - 2.0
        val intensity = if (rains) 0.15 + rng.nextDouble() * 1.4 else 0.0
        val startWater = if (rains && rng.nextBoolean()) rng.nextDouble() * 1.6 else 0.0
        val forecast = buildForecast(circuit, intensity, startWater, track, rng)
        return WeatherSnapshot(
            trackTemp = track,
            airTemp = air,
            rainIntensity = intensity,
            waterLevel = startWater,
            humidity = if (rains) 0.7 + rng.nextDouble() * 0.25 else 0.35 + rng.nextDouble() * 0.25,
            forecast = forecast,
        )
    }

    fun step(
        current: WeatherSnapshot,
        circuit: Circuit,
        dtMinutes: Double,
        carsOnTrack: Int,
        rng: Random,
    ): WeatherSnapshot {
        val drift = (rng.nextDouble() - 0.48) * 0.08
        val intensity = (current.rainIntensity + drift).coerceIn(0.0, 2.4)
        val dt = dtMinutes / 2.5
        val drainage = circuit.drainage * current.trackTemp * dt
        val dispersal = carsOnTrack * 0.0018 * dt
        val water = max(0.0, current.waterLevel + intensity * dt - drainage - dispersal)
        val evaporativeCooling = if (intensity > 0.05) -0.8 else 0.15
        val trackTemp = (current.trackTemp + evaporativeCooling * dt * 0.4 + (rng.nextDouble() - 0.5) * 0.2)
            .coerceIn(12.0, 58.0)
        return current.copy(
            rainIntensity = intensity,
            waterLevel = water,
            trackTemp = trackTemp,
        )
    }

    fun optimalCompound(waterLevel: Double, availableDry: List<TyreCompound>): TyreCompound {
        return when {
            waterLevel > INTER_MAX -> TyreCompound.WET
            waterLevel >= SLICK_MAX -> TyreCompound.INTERMEDIATE
            else -> availableDry.maxByOrNull { it.grip } ?: TyreCompound.C3
        }
    }

    fun crossoverStable(samples: List<WeatherSample>): Boolean {
        if (samples.size < 3) return true
        var flips = 0
        var prev = bucket(samples.first().waterLevel)
        for (s in samples.drop(1)) {
            val b = bucket(s.waterLevel)
            if (b != prev) flips++
            prev = b
        }
        return flips <= samples.size / 3
    }

    fun bucket(water: Double): Int = when {
        water < SLICK_MAX -> 0
        water <= INTER_MAX -> 1
        else -> 2
    }

    private fun buildForecast(
        circuit: Circuit,
        startIntensity: Double,
        startWater: Double,
        trackTemp: Double,
        rng: Random,
    ): List<WeatherSample> {
        val samples = ArrayList<WeatherSample>(circuit.laps + 1)
        var intensity = startIntensity
        var water = startWater
        var temp = trackTemp
        val stormLap = if (rng.nextDouble() < circuit.rainChance / 180.0) rng.nextInt(8, circuit.laps.coerceAtLeast(9)) else -1
        for (lap in 0..circuit.laps) {
            if (lap == stormLap) intensity = 0.9 + rng.nextDouble() * 1.1
            if (lap == stormLap + 8) intensity *= 0.35
            intensity = (intensity + (rng.nextDouble() - 0.5) * 0.12).coerceIn(0.0, 2.4)
            val drainage = circuit.drainage * temp
            water = max(0.0, water + intensity * 0.55 - drainage * 0.55 - 0.04)
            temp = (temp + if (intensity > 0.2) -0.15 else 0.05).coerceIn(12.0, 58.0)
            samples += WeatherSample(lap, intensity, water, temp)
        }
        return samples
    }
}
