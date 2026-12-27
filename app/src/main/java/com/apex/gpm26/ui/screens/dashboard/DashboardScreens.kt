package com.apex.gpm26.ui.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apex.gpm26.model.AeroMode
import com.apex.gpm26.model.CareerState
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.ui.cars.CarCameraAngle
import com.apex.gpm26.ui.cars.F1Car2026Stage
import com.apex.gpm26.ui.components.ApexCard
import com.apex.gpm26.ui.components.ApexScaffold
import com.apex.gpm26.ui.components.LiveryBar
import com.apex.gpm26.ui.components.MoneyText
import com.apex.gpm26.ui.components.NavTile
import com.apex.gpm26.ui.components.PrimaryButton
import com.apex.gpm26.ui.components.ScrollColumn
import com.apex.gpm26.ui.components.SectionLabel
import com.apex.gpm26.ui.components.TeamSwatch
import com.apex.gpm26.ui.components.TrackCanvas
import com.apex.gpm26.ui.components.parse
import com.apex.gpm26.ui.theme.BroadcastWhite
import com.apex.gpm26.ui.theme.ErsElectricLime
import com.apex.gpm26.ui.theme.F1Crimson
import com.apex.gpm26.ui.theme.MutedSlate
import com.apex.gpm26.ui.theme.OverrideAmber
import com.apex.gpm26.ui.theme.TelemetryCyan
import com.apex.gpm26.ui.theme.TimingDense
import com.apex.gpm26.ui.theme.TimingStyle
import com.apex.gpm26.visual.F1Car2026VisualState

@Composable
fun DashboardScreen(
    career: CareerState,
    onHq: () -> Unit,
    onRnd: () -> Unit,
    onFacilities: () -> Unit,
    onMarket: () -> Unit,
    onWeekend: () -> Unit,
    onStandings: () -> Unit,
    onRoster: () -> Unit,
    onSettings: () -> Unit,
) {
    val team = career.playerTeam()
    val circuit = SeedData.circuit(career.currentRound)
    val drivers = career.driversOf(team.id)
    val teamPos = career.teams.sortedByDescending { it.constructorPoints }.indexOfFirst { it.id == team.id } + 1

    ApexScaffold(
        title = "Pit Wall HQ",
        actions = {
            IconButton(onClick = onSettings) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = MutedSlate)
            }
        },
    ) { padding ->
        ScrollColumn(padding) {
            // Hero Team & 2026 F1 Car Showcase Card
            ApexCard(Modifier.fillMaxWidth(), accent = Color.parse(team.primary)) {
                LiveryBar(team)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TeamSwatch(team, 34)
                    Column(Modifier.weight(1f)) {
                        Text(team.name, color = BroadcastWhite, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "SEASON ${career.seasonYear}  ·  ROUND ${career.currentRound}/24  ·  P$teamPos CONSTRUCTORS",
                            style = TimingDense,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                F1Car2026Stage(
                    state = F1Car2026VisualState(
                        primaryHex = team.primary,
                        secondaryHex = team.secondary,
                        accentHex = team.accent,
                        tyre = TyreCompound.C5,
                        aeroMode = AeroMode.Z_MODE,
                    ),
                    angle = CarCameraAngle.SIDE_STUDIO,
                    height = 172.dp,
                    showHudBadges = true,
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("AVAILABLE BUDGET", style = TimingDense, fontSize = 10.sp)
                        MoneyText(team.budget)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("CONSTRUCTOR PTS", style = TimingDense, fontSize = 10.sp)
                        Text("${team.constructorPoints} PTS", style = TimingStyle, color = OverrideAmber)
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (team.budget / 180_000_000.0).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                    color = TelemetryCyan,
                    trackColor = Color.White.copy(alpha = 0.08f),
                )
            }

            // Next Grand Prix Telemetry Card
            ApexCard(Modifier.fillMaxWidth(), accent = F1Crimson) {
                SectionLabel("Next Grand Prix · Round ${career.currentRound}")
                Spacer(Modifier.height(6.dp))
                Text(circuit.name, color = BroadcastWhite, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "${circuit.country} · ${circuit.laps} Laps · ${if (circuit.isStreet) "Street Circuit" else "Permanent Circuit"}",
                    color = MutedSlate,
                    fontSize = 12.sp,
                )
                Spacer(Modifier.height(10.dp))
                TrackCanvas(circuit, emptyList(), Modifier.fillMaxWidth().height(136.dp))
                Spacer(Modifier.height(12.dp))
                PrimaryButton("Enter Race Weekend", onClick = onWeekend)
            }

            // Drivers Strip
            if (drivers.isNotEmpty()) {
                ApexCard(Modifier.fillMaxWidth()) {
                    SectionLabel("Race Line-Up")
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        drivers.take(2).forEachIndexed { idx, d ->
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "CAR #${d.number} · ${if (idx == 0) "BLACK T-CAM" else "FLUO T-CAM"}",
                                    style = TimingDense,
                                    fontSize = 10.sp,
                                    color = if (idx == 0) MutedSlate else Color(0xFFEAFF00),
                                )
                                Text(d.name, color = BroadcastWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("OVR ${(d.pace + d.raceCraft) / 2} · ${d.points} pts", style = TimingDense)
                            }
                        }
                    }
                }
            }

            // Operations 2x3 Grid
            SectionLabel("Team Operations")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NavTile("Headquarters", "Sponsors & finance", Icons.Filled.Apartment, Modifier.weight(1f), TelemetryCyan, onHq)
                NavTile("Car R&D", "2026 Aero & PU", Icons.Filled.AccountTree, Modifier.weight(1f), F1Crimson, onRnd)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NavTile("Facilities", "Wind tunnel & sim", Icons.Filled.Handyman, Modifier.weight(1f), ErsElectricLime, onFacilities)
                NavTile("Driver Market", "Contracts & scouts", Icons.Filled.Groups, Modifier.weight(1f), OverrideAmber, onMarket)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NavTile("Standings", "WDC & WCC tables", Icons.Filled.Leaderboard, Modifier.weight(1f), TelemetryCyan, onStandings)
                NavTile("Custom Roster", "Import JSON grid", Icons.Outlined.UploadFile, Modifier.weight(1f), MutedSlate, onRoster)
            }
        }
    }
}
