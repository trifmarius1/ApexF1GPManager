package com.apex.gpm26.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.apex.gpm26.career.debriefRows
import com.apex.gpm26.ui.GameViewModel
import com.apex.gpm26.ui.screens.dashboard.DashboardScreen
import com.apex.gpm26.ui.screens.garage.GarageScreen
import com.apex.gpm26.ui.screens.hq.FacilitiesScreen
import com.apex.gpm26.ui.screens.hq.FactoryHubScreen
import com.apex.gpm26.ui.screens.hq.HqScreen
import com.apex.gpm26.ui.screens.hq.MarketScreen
import com.apex.gpm26.ui.screens.hq.RdScreen
import com.apex.gpm26.ui.screens.podium.DebriefScreen
import com.apex.gpm26.ui.screens.podium.PodiumScreen
import com.apex.gpm26.ui.screens.podium.StandingsScreen
import com.apex.gpm26.ui.screens.settings.RosterScreen
import com.apex.gpm26.ui.screens.settings.SettingsScreen
import com.apex.gpm26.ui.screens.splash.OnboardingScreen
import com.apex.gpm26.ui.screens.splash.SplashLegalScreen
import com.apex.gpm26.ui.screens.splash.TeamSelectScreen
import com.apex.gpm26.ui.screens.weekend.LiveRaceScreen
import com.apex.gpm26.ui.screens.weekend.QualiScreen
import com.apex.gpm26.ui.screens.weekend.WeekendHubScreen
import com.apex.gpm26.ui.theme.ApexOrange
import com.apex.gpm26.ui.theme.CarbonBlack
import com.apex.gpm26.ui.theme.CyanAccent
import com.apex.gpm26.ui.theme.LocalMotion
import com.apex.gpm26.ui.theme.MetallicSilver

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val Tabs = listOf(
    Tab(Routes.DASHBOARD, "Home", Icons.Filled.Home),
    Tab(Routes.FACTORY, "Factory", Icons.Filled.PrecisionManufacturing),
    Tab(Routes.WEEKEND, "Weekend", Icons.Filled.Flag),
    Tab(Routes.STANDINGS, "Cup", Icons.Filled.EmojiEvents),
    Tab(Routes.SETTINGS, "More", Icons.Filled.Settings),
)

@Composable
fun ApexNavHost(vm: GameViewModel) {
    val career by vm.career.collectAsStateWithLifecycle()
    val race by vm.race.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val snack = remember { SnackbarHostState() }
    val motion = LocalMotion.current
    val fade = if (motion.reduceMotion) 0 else 240
    LaunchedEffect(Unit) { vm.message.collect { snack.showSnackbar(it) } }
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val immersive = route in setOf(
        Routes.SPLASH, Routes.ONBOARDING, Routes.TEAM_SELECT,
        Routes.QUALI, Routes.RACE, Routes.PODIUM, Routes.DEBRIEF,
    )
    val showChrome = career != null && !immersive
    val useRail = LocalConfiguration.current.screenWidthDp >= 700
    val selectedTab = when (route) {
        Routes.HQ, Routes.RND, Routes.FACILITIES, Routes.MARKET, Routes.FACTORY -> Routes.FACTORY
        Routes.WEEKEND -> Routes.WEEKEND
        Routes.STANDINGS -> Routes.STANDINGS
        Routes.SETTINGS, Routes.ROSTER -> Routes.SETTINGS
        else -> Routes.DASHBOARD
    }

    fun goTab(dest: String) {
        if (dest == Routes.WEEKEND && career?.weekend == null) vm.startWeekend()
        nav.navigate(dest) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = ApexOrange,
        selectedTextColor = ApexOrange,
        indicatorColor = Color(0xFF2A1A0A),
        unselectedIconColor = MetallicSilver,
        unselectedTextColor = MetallicSilver,
    )

    Box(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxSize()) {
            if (showChrome && useRail) {
                NavigationRail(containerColor = CarbonBlack) {
                    Tabs.forEach { tab ->
                        NavigationRailItem(
                            selected = selectedTab == tab.route,
                            onClick = { goTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = androidx.compose.material3.NavigationRailItemDefaults.colors(
                                selectedIconColor = ApexOrange,
                                selectedTextColor = ApexOrange,
                                indicatorColor = Color(0xFF2A1A0A),
                                unselectedIconColor = MetallicSilver,
                            ),
                        )
                    }
                }
            }
            NavHost(
                navController = nav,
                startDestination = Routes.SPLASH,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .padding(bottom = if (showChrome && !useRail) 84.dp else 0.dp),
                enterTransition = { fadeIn(tween(fade)) },
                exitTransition = { fadeOut(tween((fade * 0.75f).toInt().coerceAtLeast(0))) },
            ) {
                composable(Routes.SPLASH) {
                    SplashLegalScreen(
                        career = career,
                        onAccept = {
                            if (career == null) nav.navigate(Routes.ONBOARDING)
                            else {
                                vm.acceptDisclaimer()
                                nav.navigate(Routes.DASHBOARD) { popUpTo(Routes.SPLASH) { inclusive = true } }
                            }
                        },
                        onContinueCareer = {
                            nav.navigate(Routes.DASHBOARD) { popUpTo(Routes.SPLASH) { inclusive = true } }
                        },
                    )
                }
                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        onSkip = { nav.navigate(Routes.TEAM_SELECT) },
                        onNext = { nav.navigate(Routes.TEAM_SELECT) },
                    )
                }
                composable(Routes.TEAM_SELECT) {
                    TeamSelectScreen { id ->
                        vm.newCareer(id)
                        vm.acceptDisclaimer()
                        vm.completeTutorial()
                        nav.navigate(Routes.DASHBOARD) { popUpTo(Routes.SPLASH) { inclusive = true } }
                    }
                }
                composable(Routes.DASHBOARD) {
                    val c = career ?: return@composable
                    DashboardScreen(
                        career = c,
                        onHq = { nav.navigate(Routes.HQ) },
                        onRnd = { nav.navigate(Routes.RND) },
                        onFacilities = { nav.navigate(Routes.FACILITIES) },
                        onMarket = { nav.navigate(Routes.MARKET) },
                        onWeekend = {
                            if (c.weekend == null) vm.startWeekend()
                            nav.navigate(Routes.WEEKEND)
                        },
                        onStandings = { nav.navigate(Routes.STANDINGS) },
                        onRoster = { nav.navigate(Routes.ROSTER) },
                        onSettings = { nav.navigate(Routes.SETTINGS) },
                    )
                }
                composable(Routes.FACTORY) {
                    FactoryHubScreen(
                        onHq = { nav.navigate(Routes.HQ) },
                        onRnd = { nav.navigate(Routes.RND) },
                        onFacilities = { nav.navigate(Routes.FACILITIES) },
                        onMarket = { nav.navigate(Routes.MARKET) },
                        onGarage = { nav.navigate(Routes.GARAGE) },
                    )
                }
                composable(Routes.GARAGE) {
                    GarageScreen(onBack = { nav.popBackStack() })
                }
                composable(Routes.HQ) {
                    val c = career ?: return@composable
                    HqScreen(c, onBack = { nav.popBackStack() }, onSignSponsor = vm::signSponsor)
                }
                composable(Routes.RND) {
                    val c = career ?: return@composable
                    RdScreen(c, { nav.popBackStack() }, vm::focusRd, vm::upgradeRd)
                }
                composable(Routes.FACILITIES) {
                    val c = career ?: return@composable
                    FacilitiesScreen(c, { nav.popBackStack() }, vm::upgradeFacility)
                }
                composable(Routes.MARKET) {
                    val c = career ?: return@composable
                    MarketScreen(c, { nav.popBackStack() }, vm::negotiate)
                }
                composable(Routes.WEEKEND) {
                    val c = career ?: return@composable
                    WeekendHubScreen(
                        career = c,
                        onBack = { nav.popBackStack() },
                        onPractice = vm::runPractice,
                        onQuali = { nav.navigate(Routes.QUALI) },
                        onRace = { nav.navigate(Routes.RACE) },
                        onWing = vm::setWing,
                        onFitPart = vm::replaceComponent,
                    )
                }
                composable(Routes.QUALI) {
                    val c = career ?: return@composable
                    QualiScreen(c, busy, { nav.popBackStack() }, vm::runQualifying) { nav.navigate(Routes.RACE) }
                }
                composable(Routes.RACE) {
                    val c = career ?: return@composable
                    LiveRaceScreen(
                        career = c,
                        snap = race ?: c.weekend?.race,
                        onBack = { nav.popBackStack() },
                        onStart = {
                            vm.prepareRace()
                            vm.startLiveRace()
                        },
                        onPause = vm::pauseRace,
                        onFinish = {
                            vm.completeRace { nav.navigate(Routes.PODIUM) }
                        },
                        onOrders = vm::setOrders,
                        onSpeed = vm::setRaceSpeed,
                    )
                    LaunchedEffect(c.weekend?.raceResults?.size, c.weekend?.phase, race?.finished) {
                        val ready = c.weekend?.raceResults?.isNotEmpty() == true
                        val done = race?.finished == true ||
                            c.weekend?.phase == com.apex.gpm26.model.WeekendPhase.PODIUM
                        if (ready && done) nav.navigate(Routes.PODIUM)
                    }
                }
                composable(Routes.PODIUM) {
                    val c = career ?: return@composable
                    androidx.compose.runtime.LaunchedEffect(c.weekend?.raceResults?.size, c.lastDebrief?.results?.size) {
                        if (c.debriefRows().isEmpty()) vm.completeRace()
                    }
                    PodiumScreen(c) {
                        vm.closePodium()
                        nav.navigate(Routes.DEBRIEF)
                    }
                }
                composable(Routes.DEBRIEF) {
                    val c = career ?: return@composable
                    DebriefScreen(c) {
                        vm.finishDebrief()
                        vm.nextRound()
                        nav.navigate(Routes.DASHBOARD) { popUpTo(Routes.DASHBOARD) { inclusive = false } }
                    }
                }
                composable(Routes.STANDINGS) {
                    val c = career ?: return@composable
                    StandingsScreen(c) { nav.popBackStack() }
                }
                composable(Routes.ROSTER) {
                    RosterScreen(onBack = { nav.popBackStack() }, onImported = {})
                }
                composable(Routes.SETTINGS) {
                    val c = career ?: return@composable
                    SettingsScreen(
                        career = c,
                        onBack = { nav.popBackStack() },
                        onHaptics = vm::setHaptics,
                        onMotion = vm::setReduceMotion,
                        onDelete = {
                            vm.deleteCareer()
                            nav.navigate(Routes.SPLASH) { popUpTo(0) { inclusive = true } }
                        },
                    )
                }
            }
        }
        if (showChrome && !useRail) {
            NavigationBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                containerColor = Color(0xEE0A0A0B),
                contentColor = CyanAccent,
            ) {
                Tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab.route,
                        onClick = { goTab(tab.route) },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = itemColors,
                    )
                }
            }
        }
        SnackbarHost(snack, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = if (showChrome && !useRail) 88.dp else 16.dp))
    }
}
