package com.apex.gpm26.ui.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apex.gpm26.model.CareerState
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.ui.components.ApexCard
import com.apex.gpm26.ui.components.ApexScaffold
import com.apex.gpm26.ui.components.LiveryBar
import com.apex.gpm26.ui.components.MoneyText
import com.apex.gpm26.ui.components.NavTile
import com.apex.gpm26.ui.components.PrimaryButton
import com.apex.gpm26.ui.components.ScrollColumn
import com.apex.gpm26.ui.components.SectionLabel
import com.apex.gpm26.ui.components.StatChip
import com.apex.gpm26.ui.components.TeamSwatch
import com.apex.gpm26.ui.components.TrackCanvas
import com.apex.gpm26.ui.theme.ApexOrange
import com.apex.gpm26.ui.theme.CardShape
import com.apex.gpm26.ui.theme.CyanAccent
import com.apex.gpm26.ui.theme.MetallicSilver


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
    ApexScaffold(
        title = "Apex HQ",
        actions = {
            IconButton(onClick = onSettings) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings")
            }
        },
    ) { padding ->
        BoxWithConstraints {
            val columns = if (maxWidth > 840.dp) 3 else if (maxWidth > 600.dp) 2 else 1
            ScrollColumn(padding) {
                ApexCard(Modifier.fillMaxWidth(), accent = Color.parseSafe(team.primary)) {
                    LiveryBar(team)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TeamSwatch(team, 36)
                        Column(Modifier.weight(1f)) {
                            Text(team.name, color = Color.White, fontSize = 22.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            Text("Season ${career.seasonYear}  ·  Round ${career.currentRound} / 24", color = MetallicSilver)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Available budget", color = MetallicSilver)
                        MoneyText(team.budget)
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (team.budget / 180_000_000.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(androidx.compose.foundation.shape.CircleShape),
                        color = CyanAccent,
                        trackColor = Color.White.copy(alpha = 0.08f),
                    )
                }
                ApexCard(Modifier.fillMaxWidth(), accent = ApexOrange) {
                    SectionLabel("Next race")
                    Spacer(Modifier.height(6.dp))
                    Text(circuit.name, color = Color.White, fontSize = 22.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    Text("${circuit.country}  ·  ${circuit.laps} laps  ·  ${circuit.lengthKm} km  ·  rain ${circuit.rainChance}%", color = MetallicSilver)
                    Spacer(Modifier.height(10.dp))
                    TrackCanvas(circuit, emptyList(), Modifier.fillMaxWidth().height(120.dp).clip(CardShape))
                    Spacer(Modifier.height(10.dp))
                    Text("Tyres  ${circuit.availableCompounds.joinToString("  ·  ") { it.code }}", color = CyanAccent, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
                    Spacer(Modifier.height(14.dp))
                    PrimaryButton("Open race weekend") { onWeekend() }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    drivers.take(2).forEach { d ->
                        StatChip(d.name.substringAfterLast(' '), "${d.points} pts", Modifier.weight(1f))
                    }
                    StatChip("Constructors", "${team.constructorPoints}", Modifier.weight(1f))
                }
                data class Tile(val title: String, val subtitle: String, val icon: ImageVector, val onClick: () -> Unit)
                val tiles = listOf(
                    Tile("Headquarters", "Staff, morale, sponsors", Icons.Filled.Apartment, onHq),
                    Tile("R&D", "Aero · chassis · PU · durability", Icons.Filled.AccountTree, onRnd),
                    Tile("Facilities", "HQ, pit crew, tunnel, sim", Icons.Filled.Handyman, onFacilities),
                    Tile("Driver market", "Contracts and free agents", Icons.Filled.Groups, onMarket),
                    Tile("Standings", "Drivers and constructors", Icons.Filled.Leaderboard, onStandings),
                    Tile("Roster editor", "Local JSON import", Icons.Outlined.UploadFile, onRoster),
                )
                if (columns == 1) {
                    tiles.forEach { tile ->
                        NavTile(tile.title, tile.subtitle, tile.onClick, icon = {
                            Icon(tile.icon, contentDescription = null, tint = ApexOrange)
                        })
                    }
                } else {
                    tiles.chunked(columns).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { tile ->
                                NavTile(tile.title, tile.subtitle, tile.onClick, Modifier.weight(1f), icon = {
                                    Icon(tile.icon, contentDescription = null, tint = ApexOrange)
                                })
                            }
                            if (row.size < columns) repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}

private fun Color.Companion.parseSafe(hex: String): Color {
    val h = hex.removePrefix("#")
    val v = h.toLongOrNull(16) ?: return Color.White
    return Color(0xFF000000 or v)
}
