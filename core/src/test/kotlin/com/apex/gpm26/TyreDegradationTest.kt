package com.apex.gpm26

import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.sim.TyreDegradationModel
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.pow

class TyreDegradationTest {

    @Test
    fun wearFormulaMatchesSpec() {
        val aggression = 50
        val abrasiveness = 5
        val thermal = 1.0
        val expected = TyreCompound.C3.baseWear * (1 + abrasiveness / 5.0) * (1 + (aggression - 50) / 100.0) * thermal
        val actual = TyreDegradationModel.wearPerLap(TyreCompound.C3, abrasiveness, aggression, thermal, 0.0, 0.0)
        assertEquals(expected, actual, 1e-9)
    }

    @Test
    fun paceLossAboveCliffUsesPowerCurve() {
        val health = 80.0
        val cliff = 26.0
        val expected = ((100.0 - health) / 100.0).pow(1.8) * 2.2
        assertEquals(expected, TyreDegradationModel.paceLossSeconds(health, cliff), 1e-9)
    }

    @Test
    fun paceLossBelowCliffIsSevere() {
        val health = 10.0
        val cliff = 26.0
        val expected = 2.2 + ((cliff - health) / cliff).pow(3.0) * 6.5
        val actual = TyreDegradationModel.paceLossSeconds(health, cliff)
        assertEquals(expected, actual, 1e-9)
        assertTrue(actual > TyreDegradationModel.paceLossSeconds(cliff, cliff))
    }

    @Test
    fun slicksPenaltyInStandingWater() {
        val dry = TyreDegradationModel.conditionMismatch(TyreCompound.C3, 3.0)
        val wet = TyreDegradationModel.conditionMismatch(TyreCompound.WET, 3.0)
        assertTrue(dry > 1.0)
        assertTrue(wet < 0.2)
    }

    @Test
    fun intermediatesOptimalInCrossoverBand() {
        val grip = TyreDegradationModel.gripFactor(TyreCompound.INTERMEDIATE, 90.0, 1.5, 70.0, 2.0)
        val slick = TyreDegradationModel.gripFactor(TyreCompound.C3, 90.0, 1.5, 94.0, 2.0)
        assertTrue(grip > slick)
    }
}
