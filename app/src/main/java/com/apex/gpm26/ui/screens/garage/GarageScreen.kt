package com.apex.gpm26.ui.screens.garage

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apex.gpm26.model.TyreCompound
import com.apex.gpm26.seed.SeedData
import com.apex.gpm26.ui.components.ApexCard
import com.apex.gpm26.ui.components.ApexScaffold
import com.apex.gpm26.ui.components.PhotoCarView
import com.apex.gpm26.ui.components.ScrollColumn
import com.apex.gpm26.ui.components.SectionLabel
import com.apex.gpm26.ui.components.onTyreColor
import com.apex.gpm26.ui.components.parse
import com.apex.gpm26.ui.components.tyreColor
import com.apex.gpm26.ui.theme.CyanAccent
import com.apex.gpm26.ui.theme.MetallicSilver

@Composable
fun GarageScreen(onBack: () -> Unit) {
    val teams = SeedData.teams
    var index by remember { mutableIntStateOf(0) }
    var compound by remember { mutableStateOf(TyreCompound.C3) }
    var yaw by remember { mutableFloatStateOf(32f) }
    var elevation by remember { mutableFloatStateOf(28f) }
    val team = teams[index]
    ApexScaffold("Cars", onBack) { padding ->
        ScrollColumn(padding) {
            SectionLabel("Constructor")
            Text(team.name, color = Color.White, fontSize = 22.sp)
            Text(
                "Drag the car. A full turn shows every corner. The sidewalls follow the compound.",
                color = MetallicSilver,
                fontSize = 13.sp,
            )
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                teams.forEachIndexed { i, item ->
                    FilterChip(
                        selected = i == index,
                        onClick = { index = i },
                        label = { Text(item.name.substringBefore(' '), fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color.parse(item.primary),
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
            ApexCard {
                PhotoCarView(
                    teamId = team.id,
                    tyre = compound,
                    yawDeg = yaw,
                    elevationDeg = elevation,
                    modifier = Modifier.fillMaxWidth().height(280.dp),
                    onDrag = { dx, dy ->
                        yaw = wrap360(yaw + dx * 0.45f)
                        elevation = (elevation - dy * 0.15f).coerceIn(12f, 82f)
                    },
                )
                Text(
                    "Yaw ${yaw.toInt()}°   ·   camera ${elevation.toInt()}°   ·   ${compound.label}",
                    color = CyanAccent,
                    fontSize = 13.sp,
                )
            }
            SectionLabel("Tyre compound")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TyreCompound.entries.forEach { tyre ->
                    val fill = tyreColor(tyre.code)
                    val selected = tyre == compound
                    val ink = if (selected) onTyreColor(fill) else fill
                    FilterChip(
                        selected = selected,
                        onClick = { compound = tyre },
                        label = {
                            Text(
                                tyre.code,
                                color = ink,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = fill,
                            selectedLabelColor = onTyreColor(fill),
                        ),
                    )
                }
            }
            Text(sidewallNote(compound), color = MetallicSilver, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
        }
    }
}

private fun sidewallNote(compound: TyreCompound): String = when (compound) {
    TyreCompound.C3 -> "Medium. Sidewalls are white."
    TyreCompound.C6 -> "Softest dry tyre. Sidewalls are red."
    TyreCompound.C5 -> "Soft. Sidewalls are red-orange, a step harder than the softest."
    TyreCompound.INTERMEDIATE -> "Intermediate. Sidewalls are green."
    TyreCompound.WET -> "Wet. Sidewalls are blue."
    TyreCompound.C1 -> "Hard. Sidewalls are light silver."
    TyreCompound.C2 -> "Med-hard. Sidewalls are grey."
    TyreCompound.C4 -> "Med-soft. Sidewalls are amber."
}

private fun wrap360(value: Float): Float {
    val spun = value % 360f
    return if (spun < 0f) spun + 360f else spun
}
