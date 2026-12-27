package com.apex.gpm26.ui.screens.settings

import android.content.Context
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.apex.gpm26.legal.Legal
import com.apex.gpm26.model.CareerState
import com.apex.gpm26.roster.RosterImporter
import com.apex.gpm26.ui.components.ApexCard
import com.apex.gpm26.ui.components.ApexScaffold
import com.apex.gpm26.ui.components.GhostButton
import com.apex.gpm26.ui.components.PrimaryButton
import com.apex.gpm26.ui.components.ScrollColumn
import com.apex.gpm26.ui.components.SectionLabel
import com.apex.gpm26.ui.theme.ApexOrange
import com.apex.gpm26.ui.theme.CyanAccent
import com.apex.gpm26.ui.theme.MetallicSilver
import java.io.File

@Composable
fun SettingsScreen(
    career: CareerState,
    onBack: () -> Unit,
    onHaptics: (Boolean) -> Unit,
    onMotion: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    var confirmDelete by remember { mutableStateOf(false) }
    ApexScaffold("Settings", onBack) { padding ->
        ScrollColumn(padding) {
            ApexCard {
                SectionLabel("Comfort")
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Haptics", Modifier.weight(1f), color = Color.White)
                    Switch(
                        checked = career.haptics,
                        onCheckedChange = onHaptics,
                        colors = SwitchDefaults.colors(checkedTrackColor = ApexOrange, checkedThumbColor = Color.Black),
                    )
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Reduce motion", Modifier.weight(1f), color = Color.White)
                    Switch(
                        checked = career.reduceMotion,
                        onCheckedChange = onMotion,
                        colors = SwitchDefaults.colors(checkedTrackColor = CyanAccent, checkedThumbColor = Color.Black),
                    )
                }
            }
            ApexCard {
                SectionLabel("Legal")
                Spacer(Modifier.height(8.dp))
                Text(Legal.DISCLAIMER, color = Color.White)
                Spacer(Modifier.height(8.dp))
                Text(Legal.PRIVACY, color = MetallicSilver)
            }
            ApexCard {
                SectionLabel("Save")
                Spacer(Modifier.height(8.dp))
                Text("Career ${career.careerId}", color = Color.White)
                Text("Round ${career.currentRound}  ·  all data stays on this device.", color = MetallicSilver)
            }
            if (!confirmDelete) {
                GhostButton("Delete career") { confirmDelete = true }
            } else {
                Text("Delete this career? This cannot be undone.", color = Color.White)
                PrimaryButton("Confirm delete") { onDelete() }
                GhostButton("Keep career") { confirmDelete = false }
            }
        }
    }
}

@Composable
fun RosterScreen(onBack: () -> Unit, onImported: (String) -> String) {
    val context = LocalContext.current
    var status by remember { mutableStateOf("Load the bundled sample or a JSON file in app storage.") }
    ApexScaffold("Custom Roster", onBack) { padding ->
        ScrollColumn(padding) {
            ApexCard(accent = ApexOrange) {
                SectionLabel("Local JSON import")
                Spacer(Modifier.height(8.dp))
                Text("Files stay on device. Hidden real-world alias fields are stripped. Max 256 KB.", color = MetallicSilver)
                Spacer(Modifier.height(8.dp))
                Text(status, color = Color.White)
            }
            PrimaryButton("Validate bundled sample") {
                val sample = context.assets.open("sample_roster.json").bufferedReader().use { it.readText() }
                val result = RosterImporter.parse(sample)
                status = if (result.ok) onImported(sample) else result.errors.joinToString()
            }
            GhostButton("Scan imports folder") {
                val dir = File(context.filesDir, "imports").apply { mkdirs() }
                val file = dir.listFiles()?.firstOrNull { it.extension == "json" }
                status = if (file == null) {
                    "No JSON in ${dir.absolutePath}"
                } else {
                    val raw = file.readText()
                    val result = RosterImporter.parse(raw)
                    if (result.ok) onImported(raw) else result.errors.joinToString()
                }
            }
        }
    }
}

fun writeSampleRoster(context: Context) {
    File(context.filesDir, "imports").mkdirs()
}
