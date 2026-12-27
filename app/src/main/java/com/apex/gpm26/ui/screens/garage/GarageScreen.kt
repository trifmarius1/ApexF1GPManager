package com.apex.gpm26.ui.screens.garage

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apex.gpm26.model.AeroMode
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.ui.cars.CarCameraAngle
import com.apex.gpm26.ui.cars.F1Car2026Stage
import com.apex.gpm26.ui.components.ApexCard
import com.apex.gpm26.ui.components.ApexScaffold
import com.apex.gpm26.ui.components.PirelliBadge
import com.apex.gpm26.ui.components.ScrollColumn
import com.apex.gpm26.ui.components.SectionLabel
import com.apex.gpm26.ui.components.onTyreColor
import com.apex.gpm26.ui.components.parse
import com.apex.gpm26.ui.components.tyreColor
import com.apex.gpm26.ui.theme.BroadcastWhite
import com.apex.gpm26.ui.theme.CarbonObsidian
import com.apex.gpm26.ui.theme.F1Crimson
import com.apex.gpm26.ui.theme.GraphiteElevated
import com.apex.gpm26.ui.theme.HairlineBorder
import com.apex.gpm26.ui.theme.MutedSlate
import com.apex.gpm26.ui.theme.OverrideAmber
import com.apex.gpm26.ui.theme.TelemetryCyan
import com.apex.gpm26.ui.theme.TimingDense
import com.apex.gpm26.ui.theme.TimingStyle
import com.apex.gpm26.visual.F1Car2026Spec
import com.apex.gpm26.visual.F1Car2026VisualState

@Composable
fun GarageScreen(onBack: () -> Unit) {
    val teams = SeedData.teams
    var index by remember { mutableIntStateOf(0) }
    var compound by remember { mutableStateOf(TyreCompound.C5) }
    var aeroMode by remember { mutableStateOf(AeroMode.Z_MODE) }
    var overrideOn by remember { mutableStateOf(false) }
    var secondDriver by remember { mutableStateOf(false) }
    var cameraAngle by remember { mutableStateOf(CarCameraAngle.SIDE_STUDIO) }
    var yaw by remember { mutableFloatStateOf(24f) }
    var elevation by remember { mutableFloatStateOf(28f) }

    val team = teams[index]
    val carState = F1Car2026VisualState(
        primaryHex = team.primary,
        secondaryHex = team.secondary,
        accentHex = team.accent,
        isSecondDriver = secondDriver,
        tyre = compound,
        aeroMode = aeroMode,
        overrideActive = overrideOn,
        brakingIntensity = if (aeroMode == AeroMode.Z_MODE) 0.55f else 0.0f,
        rainLightOn = !compound.isDry,
    )

    ApexScaffold("2026 Car Studio", onBack) { padding ->
        ScrollColumn(padding) {
            // Constructor header + Camera switcher
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(team.name, color = BroadcastWhite, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "${team.country} · 2026 FIA Spec Chassis",
                        color = MutedSlate,
                        fontSize = 12.sp,
                    )
                }
                PirelliBadge(compound, sizeDp = 30)
            }

            // Star Showpiece: Interactive 2026 FIA F1 Car Stage
            F1Car2026Stage(
                state = carState,
                angle = cameraAngle,
                yawDeg = yaw,
                elevationDeg = elevation,
                height = 250.dp,
                onOrbitDrag = { dx, dy ->
                    yaw = (yaw + dx * 0.6f) % 360f
                    elevation = (elevation + dy * 0.35f).coerceIn(10f, 88f)
                },
            )

            // Camera Angle Selector
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CarCameraAngle.entries.forEach { angle ->
                    val active = cameraAngle == angle
                    FilterChip(
                        selected = active,
                        onClick = { cameraAngle = angle },
                        label = { Text(angle.label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = F1Crimson,
                            selectedLabelColor = BroadcastWhite,
                            containerColor = GraphiteElevated,
                            labelColor = MutedSlate,
                        ),
                    )
                }
            }

            // 2026 Active Aero, Override & T-Cam Controls
            ApexCard(Modifier.fillMaxWidth(), accent = if (aeroMode == AeroMode.X_MODE) TelemetryCyan else null) {
                SectionLabel("2026 Active Aero & Power Unit")
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = aeroMode == AeroMode.Z_MODE,
                        onClick = { aeroMode = AeroMode.Z_MODE },
                        label = { Text("Z-MODE (Corner)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BroadcastWhite,
                            selectedLabelColor = CarbonObsidian,
                        ),
                    )
                    FilterChip(
                        selected = aeroMode == AeroMode.X_MODE,
                        onClick = { aeroMode = AeroMode.X_MODE },
                        label = { Text("X-MODE (Straight)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TelemetryCyan,
                            selectedLabelColor = CarbonObsidian,
                        ),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = overrideOn,
                        onClick = { overrideOn = !overrideOn },
                        label = { Text("MOM 350 kW Override", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OverrideAmber,
                            selectedLabelColor = CarbonObsidian,
                        ),
                    )
                    FilterChip(
                        selected = secondDriver,
                        onClick = { secondDriver = !secondDriver },
                        label = { Text(if (secondDriver) "T-Cam: Car #2 (Fluo)" else "T-Cam: Car #1 (Black)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFEAFF00),
                            selectedLabelColor = CarbonObsidian,
                        ),
                    )
                }
            }

            // 18-Inch Pirelli Compound Selector
            ApexCard(Modifier.fillMaxWidth()) {
                SectionLabel("18\" Pirelli Sidewall Compounds")
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TyreCompound.entries.forEach { c ->
                        val col = tyreColor(c.code)
                        FilterChip(
                            selected = compound == c,
                            onClick = { compound = c },
                            label = { Text("${c.code} · ${c.label}", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = col,
                                selectedLabelColor = onTyreColor(col),
                                containerColor = GraphiteElevated,
                                labelColor = BroadcastWhite,
                            ),
                        )
                    }
                }
            }

            // Constructor Livery Selector
            ApexCard(Modifier.fillMaxWidth()) {
                SectionLabel("2026 Constructor Liveries (${teams.size})")
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    teams.forEachIndexed { i, t ->
                        val primary = Color.parse(t.primary)
                        FilterChip(
                            selected = index == i,
                            onClick = { index = i },
                            label = { Text(t.name.substringBefore(' '), fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primary,
                                selectedLabelColor = onTyreColor(primary),
                                containerColor = GraphiteElevated,
                                labelColor = BroadcastWhite,
                            ),
                        )
                    }
                }
            }

            // 2026 FIA Technical Regulations Spec Grid
            ApexCard(Modifier.fillMaxWidth()) {
                SectionLabel("2026 FIA Technical Specification")
                Spacer(Modifier.height(10.dp))
                F1Car2026Spec.techSpecChips.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pair.forEach { (k, v) ->
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(GraphiteElevated)
                                    .border(1.dp, HairlineBorder, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Column {
                                    Text(k, style = TimingDense, fontSize = 10.sp)
                                    Text(v, style = TimingStyle, fontSize = 13.sp, color = BroadcastWhite)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
