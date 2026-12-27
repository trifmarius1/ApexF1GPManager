package com.apex.gpm26

import com.apex.gpm26.ui.navigation.AllRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteInventoryTest {
    @Test
    fun fifteenScreensExist() {
        assertTrue(AllRoutes.size >= 15)
        listOf("splash", "dashboard", "hq", "rnd", "facilities", "market", "weekend", "quali", "race", "podium", "debrief", "standings", "roster", "settings", "onboarding", "garage", "factory", "team_select").forEach {
            assertTrue("missing $it", AllRoutes.any { r -> r.contains(it) })
        }
    }

    @Test
    fun routesAreUniqueAndRegistered() {
        assertEquals(AllRoutes.size, AllRoutes.toSet().size)
        assertTrue(AllRoutes.contains("garage"))
        assertTrue(AllRoutes.contains("team_select"))
    }

    @Test
    fun packageName() {
        assertEquals("com.apex.gpm26", BuildConfig.APPLICATION_ID.removeSuffix(".debug"))
    }
}
