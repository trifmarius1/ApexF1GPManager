package com.apex.gpm26.ui.screens.hq

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.apex.gpm26.management.FacilityService
import com.apex.gpm26.management.ResearchService
import com.apex.gpm26.model.CareerState
import com.apex.gpm26.model.FacilityType
import com.apex.gpm26.model.MarketOffer
import com.apex.gpm26.model.RdDepartment
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.ui.components.ApexCard
import com.apex.gpm26.ui.components.ApexScaffold
import com.apex.gpm26.ui.components.GhostButton
import com.apex.gpm26.ui.components.MoneyText
import com.apex.gpm26.ui.components.NavTile
import com.apex.gpm26.ui.components.PrimaryButton
import com.apex.gpm26.ui.components.ScrollColumn
import com.apex.gpm26.ui.components.SectionLabel
import com.apex.gpm26.ui.theme.ApexOrange
import com.apex.gpm26.ui.theme.CyanAccent
import com.apex.gpm26.ui.theme.MetallicSilver
import com.apex.gpm26.util.Format

@Composable
fun FactoryHubScreen(
    onHq: () -> Unit,
    onRnd: () -> Unit,
    onFacilities: () -> Unit,
    onMarket: () -> Unit,
    onGarage: () -> Unit,
) {
    ApexScaffold("Factory") { padding ->
        ScrollColumn(padding) {
            Text("Develop the team", color = Color.White, style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
            Text("Operations, research, plant and the driver market.", color = MetallicSilver)
            NavTile("Headquarters", "Staff, morale, sponsor slots", onHq) {
                Icon(Icons.Filled.Apartment, null, tint = ApexOrange)
            }
            NavTile("Research & development", "Four departments, levels 1–20", onRnd) {
                Icon(Icons.Filled.AccountTree, null, tint = ApexOrange)
            }
            NavTile("Facilities", "HQ, pit crew, tunnel, simulator", onFacilities) {
                Icon(Icons.Filled.Handyman, null, tint = ApexOrange)
            }
            NavTile("Driver market", "Negotiate seats and free agents", onMarket) {
                Icon(Icons.Filled.Groups, null, tint = ApexOrange)
            }
            NavTile("Cars", "Every constructor, full orbit, tyre colours", onGarage) {
                Icon(Icons.Filled.DirectionsCar, null, tint = ApexOrange)
            }
        }
    }
}

@Composable
fun HqScreen(career: CareerState, onBack: () -> Unit, onSignSponsor: (String) -> Unit) {
    val team = career.playerTeam()
    ApexScaffold("Headquarters", onBack) { padding ->
        ScrollColumn(padding) {
            ApexCard(accent = ApexOrange) {
                Text(team.name, color = Color.White, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
                Text("HQ level ${team.hqLevel}  ·  morale ${team.morale}", color = MetallicSilver)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Cash", color = MetallicSilver)
                    MoneyText(team.budget)
                }
            }
            ApexCard {
                SectionLabel("Sponsors")
                Spacer(Modifier.height(8.dp))
                team.sponsors.forEach {
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(it.name, color = Color.White)
                            Text("${it.remainingRaces} races left", color = MetallicSilver, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                        }
                        Text("${Format.money(it.perRace)} / race", color = CyanAccent)
                    }
                }
            }
            SectionLabel("Available partners")
            SeedData.fictionalSponsors.filter { s -> team.sponsors.none { it.id == s.first } }.take(4).forEach { s ->
                GhostButton("Sign ${s.second}") { onSignSponsor(s.first) }
            }
        }
    }
}

@Composable
fun RdScreen(career: CareerState, onBack: () -> Unit, onFocus: (RdDepartment) -> Unit, onUpgrade: (RdDepartment) -> Unit) {
    val team = career.playerTeam()
    ApexScaffold("Research", onBack) { padding ->
        ScrollColumn(padding) {
            Text(ResearchService.effectsSummary(team.rd), color = MetallicSilver)
            RdDepartment.entries.forEach { dept ->
                val level = when (dept) {
                    RdDepartment.AERODYNAMICS -> team.rd.aeroLevel
                    RdDepartment.CHASSIS -> team.rd.chassisLevel
                    RdDepartment.POWERTRAIN -> team.rd.powertrainLevel
                    RdDepartment.DURABILITY -> team.rd.durabilityLevel
                }
                val prog = when (dept) {
                    RdDepartment.AERODYNAMICS -> team.rd.aeroProgress
                    RdDepartment.CHASSIS -> team.rd.chassisProgress
                    RdDepartment.POWERTRAIN -> team.rd.powertrainProgress
                    RdDepartment.DURABILITY -> team.rd.durabilityProgress
                }
                val focused = team.rd.focus == dept
                ApexCard(accent = if (focused) CyanAccent else null) {
                    Text(dept.name.replace('_', ' '), color = if (focused) CyanAccent else Color.White)
                    Text("Level $level / ${ResearchService.MAX_LEVEL}  ·  next ${Format.money(ResearchService.upgradeCost(level))}", color = MetallicSilver)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { prog.toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = ApexOrange,
                        trackColor = Color.White.copy(alpha = 0.08f),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = focused,
                            onClick = { onFocus(dept) },
                            label = { Text("Focus") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanAccent, selectedLabelColor = Color.Black),
                        )
                        FilterChip(
                            selected = false,
                            onClick = { onUpgrade(dept) },
                            label = { Text("Fund upgrade") },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FacilitiesScreen(career: CareerState, onBack: () -> Unit, onUpgrade: (FacilityType) -> Unit) {
    val team = career.playerTeam()
    ApexScaffold("Facilities", onBack) { padding ->
        ScrollColumn(padding) {
            FacilityType.entries.forEach { type ->
                val level = FacilityService.level(team, type)
                ApexCard {
                    Text(type.name.replace('_', ' '), color = Color.White, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                    Text("Level $level / ${FacilityService.maxLevel(type)}", color = MetallicSilver)
                    LinearProgressIndicator(
                        progress = { level / FacilityService.maxLevel(type).toFloat() },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).height(8.dp).clip(CircleShape),
                        color = CyanAccent,
                        trackColor = Color.White.copy(alpha = 0.08f),
                    )
                    val capped = level >= FacilityService.maxLevel(type)
                    Text(
                        if (capped) "At maximum" else "Upgrade ${Format.money(FacilityService.cost(type, level))}",
                        color = CyanAccent,
                    )
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton("Upgrade", enabled = !capped) { onUpgrade(type) }
                }
            }
        }
    }
}

@Composable
fun MarketScreen(career: CareerState, onBack: () -> Unit, onOffer: (MarketOffer) -> Unit) {
    ApexScaffold("Driver Market", onBack) { padding ->
        ScrollColumn(padding) {
            SectionLabel("Your seats")
            career.driversOf(career.playerTeamId).forEach { d ->
                ApexCard {
                    Text("${d.name}  ·  #${d.number}", color = Color.White, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                    Text("Pace ${d.pace}  ·  Race ${d.raceCraft}  ·  Wet ${d.wet}  ·  Exp ${d.experience}", color = MetallicSilver)
                    Text("Contract ${d.contractYears}y  ·  ${Format.money(d.salary)}", color = CyanAccent)
                }
            }
            SectionLabel("Free agents")
            career.freeAgents.forEach { d ->
                var salary by remember(d.id) { mutableLongStateOf(d.salary) }
                var years by remember(d.id) { mutableIntStateOf(2) }
                ApexCard {
                    Text(d.name, color = Color.White, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                    Text("Pace ${d.pace}  ·  value ${Format.money(d.value)}", color = MetallicSilver)
                    Text("Offer ${Format.money(salary)}  ·  $years year(s)", color = CyanAccent)
                    Slider(
                        value = salary.toFloat(),
                        onValueChange = { salary = it.toLong() },
                        valueRange = 1_800_000f..30_000_000f,
                        colors = SliderDefaults.colors(thumbColor = ApexOrange, activeTrackColor = ApexOrange),
                    )
                    Slider(
                        value = years.toFloat(),
                        onValueChange = { years = it.toInt() },
                        valueRange = 1f..3f,
                        steps = 1,
                        colors = SliderDefaults.colors(thumbColor = CyanAccent, activeTrackColor = CyanAccent),
                    )
                    PrimaryButton("Negotiate") {
                        onOffer(MarketOffer(d.id, salary, years, signingBonus = salary / 10, fromTeamId = career.playerTeamId))
                    }
                }
            }
        }
    }
}
