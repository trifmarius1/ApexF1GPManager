package com.apex.gpm26.ui.screens.podium

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apex.gpm26.career.debriefRows
import com.apex.gpm26.model.CareerState
import com.apex.gpm26.model.RaceResultRow
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.ui.components.ApexCard
import com.apex.gpm26.ui.components.ApexScaffold
import com.apex.gpm26.ui.components.PrimaryButton
import com.apex.gpm26.ui.components.ScrollColumn
import com.apex.gpm26.ui.components.SectionLabel
import com.apex.gpm26.ui.components.TrackCanvas
import com.apex.gpm26.ui.components.parse
import com.apex.gpm26.ui.components.tyreColor
import com.apex.gpm26.ui.theme.ApexOrange
import com.apex.gpm26.ui.theme.CyanAccent
import com.apex.gpm26.ui.theme.MetallicSilver
import com.apex.gpm26.ui.theme.PanelElevated
import com.apex.gpm26.util.Format

@Composable
fun PodiumScreen(career: CareerState, onContinue: () -> Unit) {
    val rows = career.debriefRows()
    val top = rows.take(3)
    ApexScaffold("Podium") { padding ->
        ScrollColumn(padding) {
            SectionLabel("Chequered flag")
            Text(
                if (rows.isEmpty()) "Waiting for the classification." else "${rows.size} cars classified",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
            )
            if (rows.isEmpty()) {
                ApexCard(accent = ApexOrange) {
                    Text("The field is still being classified. Stay on this page a moment, then open Debrief.", color = Color.White)
                }
            } else {
                top.forEach { row ->
                    val d = career.driverOrNull(row.driverId)
                    val t = career.teamOrNull(row.teamId)
                    val color = Color.parse(t?.primary ?: "#FF6B00")
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(color.copy(alpha = 0.22f))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "P${row.position}",
                            color = ApexOrange,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            modifier = Modifier.width(64.dp),
                        )
                        Column(Modifier.weight(1f)) {
                            Text(d?.name ?: row.driverId, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(t?.name ?: "", color = MetallicSilver, fontSize = 13.sp)
                        }
                        Text("${row.points}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 28.sp)
                    }
                }
                ApexCard {
                    SectionLabel("Top ten")
                    Spacer(Modifier.height(8.dp))
                    rows.take(10).forEach { row ->
                        val d = career.driverOrNull(row.driverId)
                        val t = career.teamOrNull(row.teamId)
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(Color.parse(t?.primary ?: "#888888")))
                            Spacer(Modifier.width(10.dp))
                            Text("%2d  %s".format(row.position, d?.name ?: row.driverId), color = Color.White, modifier = Modifier.weight(1f))
                            Text("${row.points}", color = ApexOrange, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            PrimaryButton("Debrief") { onContinue() }
        }
    }
}

@Composable
fun DebriefScreen(career: CareerState, onNext: () -> Unit) {
    val rows = career.debriefRows()
    val player = rows.filter { it.teamId == career.playerTeamId }
    val snap = career.debriefSnapshot()
    val circuit = SeedData.circuits.firstOrNull { it.round == (career.weekend?.round ?: career.lastDebrief?.round ?: career.currentRound) }
        ?: SeedData.circuit(career.currentRound)
    val fl = rows.firstOrNull { it.fastestLap }
    ApexScaffold("Debrief") { padding ->
        ScrollColumn(padding) {
            if (rows.isEmpty()) {
                ApexCard {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = ApexOrange)
                        Spacer(Modifier.height(12.dp))
                        Text("Building telemetry…", color = MetallicSilver)
                    }
                }
            } else {
                ApexCard(accent = ApexOrange) {
                    SectionLabel("${circuit.shortName}  ·  round ${career.weekend?.round ?: career.lastDebrief?.round ?: career.currentRound}")
                    Spacer(Modifier.height(8.dp))
                    if (player.isEmpty()) {
                        Text("No classified result for your cars.", color = MetallicSilver)
                    } else {
                        player.forEach { r ->
                            val d = career.driverOrNull(r.driverId)
                            Text(
                                "${d?.name ?: r.driverId}  ·  P${r.position}  ·  ${r.status}  ·  ${r.points} pts",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "Grid P${r.grid}  ·  pits ${r.pitStops}  ·  best ${Format.lap(r.bestLap)}",
                                color = MetallicSilver,
                                fontSize = 13.sp,
                            )
                            TyreStintRow(r)
                            r.dsqReason?.let { Text(it, color = Color(0xFFFF3B30)) }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
                ApexCard {
                    SectionLabel("Telemetry · race gaps")
                    Spacer(Modifier.height(10.dp))
                    GapChart(rows, career)
                }
                if (snap != null) {
                    ApexCard {
                        SectionLabel("Track · finishing order")
                        Spacer(Modifier.height(8.dp))
                        TrackCanvas(circuit, snap.cars, Modifier.fillMaxWidth().height(150.dp))
                        Text(
                            "Water ${"%.2f".format(snap.weather.waterLevel)} mm  ·  SC ${snap.safetyCarLaps} laps",
                            color = MetallicSilver,
                            fontSize = 12.sp,
                        )
                    }
                }
                if (fl != null) {
                    ApexCard(accent = CyanAccent) {
                        SectionLabel("Fastest lap")
                        Text(
                            "${career.driverOrNull(fl.driverId)?.name ?: fl.driverId}  ·  ${Format.lap(fl.bestLap)}",
                            color = CyanAccent,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            if (fl.classified && fl.position in 1..10) "Finished in the top ten — 1 extra point."
                            else "Outside the top ten — the lap is recorded, no point.",
                            color = MetallicSilver,
                            fontSize = 12.sp,
                        )
                    }
                }
                ApexCard {
                    SectionLabel("Classification")
                    Spacer(Modifier.height(8.dp))
                    rows.forEach { r ->
                        val d = career.driverOrNull(r.driverId)
                        val t = career.teamOrNull(r.teamId)
                        val mine = r.teamId == career.playerTeamId
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.width(6.dp).height(22.dp).background(Color.parse(t?.primary ?: "#888888")))
                            Spacer(Modifier.width(8.dp))
                            Text("%2d".format(r.position), color = ApexOrange, fontFamily = FontFamily.Monospace, modifier = Modifier.width(28.dp))
                            Text(
                                d?.name ?: r.driverId,
                                color = if (mine) CyanAccent else Color.White,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(Format.lap(r.totalTime), color = MetallicSilver, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                            Spacer(Modifier.width(8.dp))
                            Text("%2d".format(r.points), color = ApexOrange, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
            PrimaryButton("Travel to next round") { onNext() }
        }
    }
}

@Composable
private fun TyreStintRow(row: RaceResultRow) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
        if (row.compoundsUsed.isEmpty()) {
            Text("No tyre data", color = MetallicSilver, fontSize = 12.sp)
        } else {
            row.compoundsUsed.forEach { code ->
                Box(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(tyreColor(code).copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(code, color = tyreColor(code), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun GapChart(rows: List<RaceResultRow>, career: CareerState) {
    val leaderTime = rows.filter { it.totalTime > 0 }.minOfOrNull { it.totalTime } ?: 1.0
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.take(22).forEach { row ->
            val t = career.teamOrNull(row.teamId)
            val d = career.driverOrNull(row.driverId)
            val mine = row.teamId == career.playerTeamId
            val gap = if (row.totalTime <= 0.0) row.gapToLeader else (row.totalTime - leaderTime).coerceAtLeast(0.0)
            val frac = if (row.position == 1) 1f else (1.0 - (gap / 55.0).coerceIn(0.0, 0.82)).toFloat()
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("%2d".format(row.position), modifier = Modifier.width(24.dp), color = MetallicSilver, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Box(
                    Modifier
                        .weight(1f)
                        .height(if (mine) 18.dp else 14.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(PanelElevated),
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(frac.coerceIn(0.08f, 1f))
                            .background(Color.parse(t?.primary ?: "#FF6B00")),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    if (row.position == 1) "LEADER" else Format.gap(gap),
                    color = if (mine) CyanAccent else MetallicSilver,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    modifier = Modifier.width(72.dp),
                )
            }
            if (mine) {
                Text(d?.name ?: "", color = CyanAccent, fontSize = 10.sp, modifier = Modifier.padding(start = 24.dp))
            }
        }
    }
}

@Composable
fun StandingsScreen(career: CareerState, onBack: () -> Unit) {
    ApexScaffold("Championship", onBack) { padding ->
        ScrollColumn(padding) {
            ApexCard {
                SectionLabel("Drivers")
                Spacer(Modifier.height(8.dp))
                career.drivers.sortedByDescending { it.points }.forEachIndexed { i, d ->
                    val mine = d.teamId == career.playerTeamId
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("%2d  %s".format(i + 1, d.name), color = if (mine) CyanAccent else Color.White)
                        Text("${d.points}", color = ApexOrange, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            }
            ApexCard {
                SectionLabel("Constructors")
                Spacer(Modifier.height(8.dp))
                career.teams.sortedByDescending { it.constructorPoints }.forEachIndexed { i, t ->
                    val mine = t.id == career.playerTeamId
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("%2d  %s".format(i + 1, t.name), color = if (mine) CyanAccent else Color.White)
                        Text("${t.constructorPoints}", color = ApexOrange, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            }
            Text("A fastest lap scores 1 extra point when that car finishes in the top ten.", color = MetallicSilver, fontSize = 12.sp)
        }
    }
}
