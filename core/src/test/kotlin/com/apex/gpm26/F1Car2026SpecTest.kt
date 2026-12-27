package com.apex.gpm26

import com.apex.gpm26.model.AeroMode
import com.apex.gpm26.model.CarStatus
import com.apex.gpm26.model.EngineMode
import com.apex.gpm26.model.LiveCarSnapshot
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.visual.F1Car2026Spec
import com.apex.gpm26.visual.F1Car2026VisualState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class F1Car2026SpecTest {

    @Test
    fun regulationsMatch2026FiaTechnicalRules() {
        assertEquals(3400, F1Car2026Spec.WHEELBASE_MM)
        assertEquals(1900, F1Car2026Spec.OVERALL_WIDTH_MM)
        assertEquals(350, F1Car2026Spec.MGU_K_POWER_KW)
        assertEquals(768, F1Car2026Spec.MIN_WEIGHT_KG)
        assertFalse(F1Car2026Spec.HAS_LOWER_BEAM_WING)
        assertTrue(F1Car2026Spec.FRONT_WING_SPAN_MM > F1Car2026Spec.REAR_WING_SPAN_MM)
        assertTrue(F1Car2026Spec.REAR_TYRE_WIDTH_MM > F1Car2026Spec.FRONT_TYRE_WIDTH_MM)
    }

    @Test
    fun activeAeroModesDeflectFrontAndRearFlaps() {
        assertEquals(0.0f, F1Car2026Spec.flapOpening(AeroMode.Z_MODE))
        assertEquals(1.0f, F1Car2026Spec.flapOpening(AeroMode.X_MODE))
        assertTrue(F1Car2026Spec.rearFlapAngleDeg(AeroMode.Z_MODE) > F1Car2026Spec.rearFlapAngleDeg(AeroMode.X_MODE))
        assertTrue(F1Car2026Spec.frontFlapAngleDeg(AeroMode.Z_MODE) > F1Car2026Spec.frontFlapAngleDeg(AeroMode.X_MODE))
    }

    @Test
    fun tCamDistinguishesDriver1AndDriver2() {
        val d1 = F1Car2026Spec.tCamArgb(isSecondDriver = false)
        val d2 = F1Car2026Spec.tCamArgb(isSecondDriver = true)
        assertTrue(d1 != d2)
        assertEquals(0xFFEAFF00.toInt(), d2)
    }

    @Test
    fun pirelliLettersMapAllCompounds() {
        assertEquals("H", F1Car2026Spec.pirelliLetter(TyreCompound.C1))
        assertEquals("H", F1Car2026Spec.pirelliLetter(TyreCompound.C2))
        assertEquals("M", F1Car2026Spec.pirelliLetter(TyreCompound.C3))
        assertEquals("M", F1Car2026Spec.pirelliLetter(TyreCompound.C4))
        assertEquals("S", F1Car2026Spec.pirelliLetter(TyreCompound.C5))
        assertEquals("S", F1Car2026Spec.pirelliLetter(TyreCompound.C6))
        assertEquals("I", F1Car2026Spec.pirelliLetter(TyreCompound.INTERMEDIATE))
        assertEquals("W", F1Car2026Spec.pirelliLetter(TyreCompound.WET))
    }

    @Test
    fun liveCarMapsOverrideAndHarvestingTelemetry() {
        val snap = LiveCarSnapshot(
            driverId = "D1",
            teamId = "TM_PAP",
            name = "Alex Mercer",
            number = 4,
            primary = "#FF8000",
            secondary = "#000000",
            accent = "#47C7FC",
            position = 1,
            lap = 12,
            lapDistance = 0.5,
            gapAhead = 0.0,
            interval = 0.0,
            lastLap = 81.4,
            bestLap = 80.9,
            tyre = TyreCompound.C5,
            tyreHealth = 82.0,
            tyreTemp = 98.0,
            fuel = 65.0,
            battery = 84.0,
            engineMode = EngineMode.ATTACK,
            aeroMode = AeroMode.X_MODE,
            status = CarStatus.RUNNING,
            pits = 0,
            momActive = true,
        )
        val visual = F1Car2026VisualState.fromLiveCar(snap, isSecondDriver = true, isWet = false)
        assertTrue(visual.overrideActive)
        assertFalse(visual.harvesting)
        assertEquals(AeroMode.X_MODE, visual.aeroMode)
        assertTrue(visual.isSecondDriver)
        assertEquals(0.84f, visual.batteryPct, 0.001f)
    }
}
