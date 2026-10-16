package com.apex.gpm26

import com.apex.gpm26.model.EngineMode
import com.apex.gpm26.model.PowerUnitState
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.sim.DynamicWeatherSystem
import com.apex.gpm26.sim.PowerUnitModel
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.random.Random

class WeatherAndPuTest {

    @Test
    fun waterNeverNegative() {
        val circuit = SeedData.circuit(12)
        var snap = DynamicWeatherSystem.seedWeekend(circuit, Random(1))
        snap = snap.copy(waterLevel = 0.01, rainIntensity = 0.0, trackTemp = 40.0)
        repeat(80) {
            snap = DynamicWeatherSystem.step(snap, circuit, 2.0, 22, Random(it))
            assertTrue(snap.waterLevel >= 0.0)
        }
    }

    @Test
    fun weatherCrossoverStability() {
        val circuit = SeedData.circuit(12)
        repeat(40) { seed ->
            val snap = DynamicWeatherSystem.seedWeekend(circuit, Random(seed))
            assertTrue(DynamicWeatherSystem.crossoverStable(snap.forecast), "unstable seed $seed")
        }
    }

    @Test
    fun tyreBucketsMatchSpec() {
        assertEquals(0, DynamicWeatherSystem.bucket(0.79))
        assertEquals(1, DynamicWeatherSystem.bucket(0.8))
        assertEquals(1, DynamicWeatherSystem.bucket(2.4))
        assertEquals(2, DynamicWeatherSystem.bucket(2.41))
    }

    @Test
    fun powerLossBelow65() {
        val healthy = PowerUnitModel.powerMultiplier(100.0, EngineMode.BALANCED)
        val worn = PowerUnitModel.powerMultiplier(50.0, EngineMode.BALANCED)
        assertTrue(worn < healthy)
        assertEquals(0.0, PowerUnitModel.dnfProbabilityPerLap(65.0))
        assertTrue(PowerUnitModel.dnfProbabilityPerLap(10.0) > 0.02)
    }

    @Test
    fun allocationPenalties() {
        var pu = PowerUnitState("x", "t", "d", iceCount = 3)
        val first = PowerUnitModel.takeNewComponent(pu, "ICE")
        assertEquals(10, first.pendingGridPenalty)
        val second = PowerUnitModel.takeNewComponent(first.copy(pendingGridPenalty = 0), "ICE")
        assertEquals(5, second.pendingGridPenalty)
    }

    @Test
    fun momRequiresBatteryAndGap() {
        assertTrue(PowerUnitModel.canUseMom(21.0, 0.9))
        assertFalse(PowerUnitModel.canUseMom(19.0, 0.4))
        assertFalse(PowerUnitModel.canUseMom(50.0, 1.2))
    }

    @Test
    fun rampdownClipsHighSpeed() {
        assertEquals(1.0, PowerUnitModel.rampdownFactor(280.0), 1e-9)
        assertEquals(0.0, PowerUnitModel.rampdownFactor(360.0), 1e-9)
        assertTrue(PowerUnitModel.rampdownFactor(320.0) in 0.01..0.99)
    }

    @Test
    fun engineModeWearRates() {
        val pu = PowerUnitState("p", "t", "d")
        val coast = pu.withWear(EngineMode.LIFT_AND_COAST, 10.0)
        val attack = pu.withWear(EngineMode.ATTACK, 10.0)
        val qualy = pu.withWear(EngineMode.QUALY_OVERRIDE, 10.0)
        assertTrue(coast.iceHealth > attack.iceHealth)
        assertTrue(attack.iceHealth > qualy.iceHealth)
    }
}
