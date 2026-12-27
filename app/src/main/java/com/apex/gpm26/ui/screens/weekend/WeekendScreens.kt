package com.apex.gpm26.ui.screens.weekend

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apex.gpm26.model.CareerState
import com.apex.gpm26.model.CarStatus
import com.apex.gpm26.model.EngineMode
import com.apex.gpm26.model.LiveRaceSnapshot
import com.apex.gpm26.model.RaceOrders
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.model.WeekendPhase
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.sim.PowerUnitModel
import com.apex.gpm26.sim.PracticeFocus
import com.apex.gpm26.sim.RaceEngineer
import com.apex.gpm26.ui.components.ApexCard
import com.apex.gpm26.ui.components.ApexScaffold
import com.apex.gpm26.ui.components.GhostButton
import com.apex.gpm26.ui.components.PrimaryButton
import com.apex.gpm26.ui.components.ScrollColumn
import com.apex.gpm26.ui.components.SectionLabel
import com.apex.gpm26.ui.components.TonalButton
import com.apex.gpm26.ui.components.TimingTower
import com.apex.gpm26.ui.components.TrackCanvas
import com.apex.gpm26.ui.components.flagColor
import com.apex.gpm26.ui.components.onTyreColor
import com.apex.gpm26.ui.components.tyreColor
import com.apex.gpm26.ui.theme.ApexOrange
import com.apex.gpm26.ui.theme.CarbonBlack
import com.apex.gpm26.ui.theme.CyanAccent
import com.apex.gpm26.ui.theme.MetallicSilver
import com.apex.gpm26.util.Format

@Composable
fun WeekendHubScreen(
    career: CareerState,
    onBack: () -> Unit,
    onPractice: (Int, PracticeFocus) -> Unit,
    onQuali: () -> Unit,
    onRace: () -> Unit,
    onWing: (Int) -> Unit,
    onFitPart: (driverId: String, component: String) -> Unit,
) {
    val circuit = SeedData.circuit(career.currentRound)
    val w = career.weekend
    ApexScaffold("Race Weekend", onBack) { padding ->
        ScrollColumn(padding) {
            ApexCard(accent = ApexOrange) {
                SectionLabel(circuit.country)
                Text(circuit.name, color = Color.White, fontSize = 24.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                Text("${circuit.laps} laps  ·  rain risk ${circuit.rainChance}%", color = MetallicSilver)
                val wx = w?.weather
                if (wx != null) {
                    Spacer(Modifier.height(8.dp))
                    Text("Track ${wx.trackTemp.toInt()}°C  ·  water ${"%.2f".format(wx.waterLevel)} mm  ·  rain ${"%.2f".format(wx.rainIntensity)}", color = CyanAccent)
                    Text("Optimal  ${wx.optimalTyre.label}", color = ApexOrange, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                }
                Spacer(Modifier.height(10.dp))
                TrackCanvas(circuit, w?.race?.cars.orEmpty(), Modifier.fillMaxWidth().height(200.dp))
            }
            ApexCard {
                val locked = w?.parcFerme == true
                val wing = w?.setup?.wing ?: 50
                val target = if (circuit.isStreet) 72 else 38 + circuit.grip * 4
                SectionLabel(if (locked) "Parc fermé" else "Aero setup")
                Text(
                    if (locked) "Wing is sealed at $wing. Qualifying locked the car."
                    else "This circuit likes about $target wing. Set it before Q1.",
                    color = MetallicSilver,
                    fontSize = 13.sp,
                )
                if (!locked) {
                    Spacer(Modifier.height(8.dp))
                    Text("Wing  $wing", color = Color.White)
                    Slider(
                        value = wing.toFloat(),
                        onValueChange = { onWing(it.toInt()) },
                        valueRange = 10f..90f,
                        colors = SliderDefaults.colors(thumbColor = ApexOrange, activeTrackColor = ApexOrange),
                    )
                }
            }
            ApexCard {
                SectionLabel("Power unit pool")
                Text(
                    "Pool is 3 ICE, 3 turbo, 3 MGU-K and 2 energy stores. The first part past the pool is 10 grid places. Every part after that is 5.",
                    color = MetallicSilver,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(8.dp))
                career.powerUnits.filter { it.teamId == career.playerTeamId }.forEach { pu ->
                    val driver = career.drivers.firstOrNull { it.id == pu.driverId }
                    Text(driver?.name ?: pu.driverId, color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                    Text(
                        "ICE ${pu.iceCount}/${PowerUnitModel.ICE_ALLOC}  ·  turbo ${pu.turboCount}/${PowerUnitModel.TURBO_ALLOC}  ·  MGU-K ${pu.mguKCount}/${PowerUnitModel.MGUK_ALLOC}  ·  ES ${pu.esCount}/${PowerUnitModel.ES_ALLOC}",
                        color = MetallicSilver,
                        fontSize = 12.sp,
                    )
                    Text(
                        "Lowest health ${pu.minHealth.toInt()}%  ·  grid ${if (pu.pendingGridPenalty == 0) "clear" else "+${pu.pendingGridPenalty}"}",
                        color = CyanAccent,
                        fontSize = 12.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TonalButton("ICE", Modifier.weight(1f)) { onFitPart(pu.driverId, "ICE") }
                        TonalButton("Turbo", Modifier.weight(1f)) { onFitPart(pu.driverId, "TURBO") }
                        TonalButton("MGU-K", Modifier.weight(1f)) { onFitPart(pu.driverId, "MGUK") }
                        TonalButton("ES", Modifier.weight(1f)) { onFitPart(pu.driverId, "ES") }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
            ApexCard {
                SectionLabel("Free practice")
                if (w?.parcFerme == true) {
                    Text("Practice is closed. The car is in parc fermé.", color = MetallicSilver, fontSize = 13.sp)
                } else {
                    Text("Three sessions teach the car. Parc fermé locks the setup once Q1 starts.", color = MetallicSilver, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    PracticeFocus.entries.forEach { focus ->
                        GhostButton("FP · ${focus.name.replace('_', ' ').lowercase()}") {
                            val session = when {
                                w?.practice?.fp1Complete != true -> 1
                                w.practice.fp2Complete != true -> 2
                                else -> 3
                            }
                            onPractice(session, focus)
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                Text(w?.practice?.notes?.lastOrNull() ?: "No running yet.", color = MetallicSilver)
            }
            PrimaryButton("Go to qualifying") { onQuali() }
            GhostButton("Lights out") { onRace() }
        }
    }
}

@Composable
fun QualiScreen(career: CareerState, busy: Boolean, onBack: () -> Unit, onRun: (Int) -> Unit, onRace: () -> Unit) {
    val q = career.weekend?.quali
    ApexScaffold("Qualifying", onBack) { padding ->
        ScrollColumn(padding) {
            Text("Q1 drops five. Q2 drops five. Q3 sets the top twelve.", color = MetallicSilver)
            val q1Done = !q?.q1.isNullOrEmpty()
            val q2Done = !q?.q2.isNullOrEmpty()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TonalButton("Q1", Modifier.weight(1f), enabled = !busy) { onRun(1) }
                TonalButton("Q2", Modifier.weight(1f), enabled = !busy && q1Done) { onRun(2) }
                TonalButton("Q3", Modifier.weight(1f), enabled = !busy && q2Done) { onRun(3) }
            }
            listOf("Q1" to q?.q1, "Q2" to q?.q2, "Q3" to q?.q3).forEach { (label, laps) ->
                if (!laps.isNullOrEmpty()) {
                    ApexCard {
                        SectionLabel(label)
                        laps.take(12).forEachIndexed { i, lap ->
                            val name = career.drivers.firstOrNull { it.id == lap.driverId }?.name ?: lap.driverId
                            val mine = career.driversOf(career.playerTeamId).any { it.id == lap.driverId }
                            Text(
                                "%2d   %-22s   %s".format(i + 1, name, Format.lap(lap.time)),
                                color = if (mine) CyanAccent else Color.White,
                                fontSize = 13.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            )
                        }
                    }
                }
            }
            if (!q?.grid.isNullOrEmpty()) {
                PrimaryButton("Start the race") { onRace() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveRaceScreen(
    career: CareerState,
    snap: LiveRaceSnapshot?,
    onBack: () -> Unit,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onFinish: () -> Unit,
    onOrders: (String, RaceOrders) -> Unit,
    onSpeed: (Int) -> Unit,
) {
    val circuit = SeedData.circuit(career.currentRound)
    val cars = snap?.cars.orEmpty()
    val crew = career.driversOf(career.playerTeamId)
    var sheet by remember { mutableStateOf(false) }
    val flag = snap?.flag
    val wall = if (snap == null) null else cars.firstOrNull {
        it.teamId == career.playerTeamId && it.status == CarStatus.RUNNING
    }?.let { RaceEngineer.advise(it, snap, circuit) }
    ApexScaffold("Live Race", onBack) { padding ->
        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().padding(padding).background(CarbonBlack)) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(flag?.let { flagColor(it).copy(alpha = 0.18f) } ?: Color.Transparent)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(circuit.shortName.uppercase(), color = MetallicSilver, letterSpacing = 1.4.sp, fontSize = 11.sp)
                    Text("L${snap?.lap ?: 0} / ${snap?.totalLaps ?: circuit.laps}", color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 20.sp)
                    wall?.let {
                        Text(it.headline, color = ApexOrange, fontSize = 12.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(flag?.name?.replace('_', ' ') ?: "GREEN", color = flag?.let { flagColor(it) } ?: CyanAccent, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    Text("water ${"%.1f".format(snap?.weather?.waterLevel ?: 0.0)} mm", color = MetallicSilver, fontSize = 12.sp)
                }
            }
            TrackCanvas(circuit, cars, Modifier.fillMaxWidth().height(280.dp).padding(horizontal = 12.dp, vertical = 6.dp))
            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TonalButton("Play", Modifier.weight(1f), onClick = onStart)
                TonalButton("Pause", Modifier.weight(1f), onClick = onPause)
                TonalButton("Skip", Modifier.weight(1f), onClick = onFinish)
            }
            Row(Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1, 2, 4, 8, 16).forEach { s ->
                    FilterChip(
                        selected = career.raceSpeed == s,
                        onClick = { onSpeed(s) },
                        label = { Text("${s}×") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ApexOrange, selectedLabelColor = Color.White),
                    )
                }
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                TimingTower(cars, playerTeamId = career.playerTeamId, fastestLapDriverId = snap?.fastestLapDriverId)
                snap?.messages?.takeLast(3)?.forEach {
                    Text(it, color = MetallicSilver, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp))
                }
            }
        }
        FloatingActionButton(
            onClick = { sheet = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
            containerColor = ApexOrange,
            contentColor = Color.White,
        ) {
            Icon(Icons.Filled.Tune, contentDescription = "Strategy")
        }
        }
    }
    if (sheet && crew.isNotEmpty()) {
        ModalBottomSheet(
            onDismissRequest = { sheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = com.apex.gpm26.ui.theme.GraphiteSurface,
        ) {
            StrategyPanel(career, snap, circuit, crew.map { it.id }) { id, orders -> onOrders(id, orders) }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StrategyPanel(
    career: CareerState,
    snap: LiveRaceSnapshot?,
    circuit: com.apex.gpm26.model.Circuit,
    driverIds: List<String>,
    onChange: (String, RaceOrders) -> Unit,
) {
    var selected by remember(driverIds) { mutableStateOf(driverIds.first()) }
    val orders = career.weekend?.playerOrders?.get(selected) ?: RaceOrders()
    var agg by remember(selected, orders.aggression) { mutableIntStateOf(orders.aggression) }
    val live = snap?.cars?.firstOrNull { it.driverId == selected }
    val call = if (snap != null && live != null) RaceEngineer.advise(live, snap, circuit) else null
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionLabel("Pit wall")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            driverIds.forEach { id ->
                val name = career.drivers.firstOrNull { it.id == id }?.name?.substringAfterLast(' ') ?: id
                FilterChip(
                    selected = selected == id,
                    onClick = { selected = id },
                    label = { Text(name) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ApexOrange, selectedLabelColor = Color.Black),
                )
            }
        }
        if (call != null) {
            Text(call.headline, color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text(call.detail, color = MetallicSilver, fontSize = 13.sp)
            val boxFor = call.suggestCompound
            if (call.suggestPit && boxFor != null) {
                TonalButton("Box for ${boxFor.code}", Modifier.fillMaxWidth()) {
                    onChange(
                        selected,
                        orders.copy(
                            pitThisLap = true,
                            pitCompound = boxFor,
                            preferUndercut = call.kind == com.apex.gpm26.sim.CallKind.UNDERCUT,
                        ),
                    )
                }
            }
        }
        Text("Engine mode", color = MetallicSilver, fontSize = 12.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            EngineMode.entries.forEach { m ->
                FilterChip(
                    selected = orders.engineMode == m,
                    onClick = { onChange(selected, orders.copy(engineMode = m)) },
                    label = { Text(m.label, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanAccent, selectedLabelColor = Color.Black),
                )
            }
        }
        Text("Aggression  $agg", color = Color.White)
        Slider(
            value = agg.toFloat(),
            onValueChange = {
                agg = it.toInt()
                onChange(selected, orders.copy(aggression = agg))
            },
            valueRange = 20f..90f,
            colors = SliderDefaults.colors(thumbColor = ApexOrange, activeTrackColor = ApexOrange),
        )
        Text("Box this lap", color = MetallicSilver, fontSize = 12.sp)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (circuit.availableCompounds + TyreCompound.INTERMEDIATE + TyreCompound.WET).distinct().forEach { t ->
                val fill = tyreColor(t.code)
                val picked = orders.pitCompound == t || (!orders.pitThisLap && orders.startCompound == t)
                val ink = if (picked) onTyreColor(fill) else fill
                FilterChip(
                    selected = picked,
                    onClick = { onChange(selected, orders.copy(pitThisLap = true, pitCompound = t)) },
                    label = {
                        Text(
                            t.code,
                            color = ink,
                            fontWeight = if (picked) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = fill,
                        selectedLabelColor = onTyreColor(fill),
                    ),
                )
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = orders.momRequested,
                onClick = { onChange(selected, orders.copy(momRequested = !orders.momRequested)) },
                label = { Text("MOM") },
            )
            FilterChip(
                selected = orders.pitThisLap,
                onClick = { onChange(selected, orders.copy(pitThisLap = !orders.pitThisLap)) },
                label = { Text("Pit confirm") },
            )
            FilterChip(
                selected = orders.holdStation,
                onClick = { onChange(selected, orders.copy(holdStation = !orders.holdStation)) },
                label = { Text("Hold station") },
            )
            FilterChip(
                selected = orders.engineMode == EngineMode.ATTACK && orders.aggression >= 75,
                onClick = { onChange(selected, orders.copy(engineMode = EngineMode.ATTACK, aggression = 78)) },
                label = { Text("Push lap") },
            )
        }
    }
}

fun weekendDestination(phase: WeekendPhase?): String = when (phase) {
    WeekendPhase.Q1, WeekendPhase.Q2, WeekendPhase.Q3 -> "quali"
    WeekendPhase.RACE -> "race"
    WeekendPhase.PODIUM -> "podium"
    WeekendPhase.DEBRIEF, WeekendPhase.COMPLETE -> "debrief"
    else -> "weekend"
}
