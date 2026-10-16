package com.apex.gpm26.roster

import com.apex.gpm26.model.AiGoal
import com.apex.gpm26.model.AiPersonality
import com.apex.gpm26.model.DriverTemplate
import com.apex.gpm26.model.TeamTemplate
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

/**
 * Local-only community roster import. Hardened against oversized payloads,
 * unexpected types, path traversal in IDs, and hidden real-world alias fields.
 *
 * The spec allows community JSON on-device. `real_alias` is stripped and never
 * surfaced — imported `name` is the only display string.
 */
object RosterImporter {
    const val MAX_BYTES = 256 * 1024
    const val MAX_TEAMS = 12
    const val MAX_DRIVERS = 30
    const val MAX_NAME = 48
    private val ID = Regex("^[A-Z0-9_]{3,24}$")
    private val HEX = Regex("^#?[0-9A-Fa-f]{6}$")
    private val CTRY = Regex("^[A-Z]{3}$")

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = false
        coerceInputValues = false
    }

    @Serializable
    data class RosterFile(
        val teams: List<ImportedTeam> = emptyList(),
        val drivers: List<ImportedDriver> = emptyList(),
    )

    @Serializable
    data class ImportedTeam(
        val id: String,
        val name: String,
        val country: String,
        val primary: String,
        val secondary: String,
        val accent: String,
        val budget: Long,
        val hq: Int = 3,
        val aero: Int = 80,
        val chassis: Int = 80,
        val powerUnit: Int = 80,
        val pit: Int = 80,
        val personality: String = "OPPORTUNISTIC",
        val goal: String = "MIDFIELD",
    )

    @Serializable
    data class ImportedDriver(
        val id: String,
        val name: String,
        val teamId: String,
        val country: String,
        val pace: Int,
        val raceCraft: Int,
        val smoothness: Int,
        val wet: Int,
        val experience: Int,
        val value: Long,
        val number: Int = 99,
    )

    data class ImportResult(
        val ok: Boolean,
        val teams: List<TeamTemplate> = emptyList(),
        val drivers: List<DriverTemplate> = emptyList(),
        val errors: List<String> = emptyList(),
    )

    fun parse(raw: String): ImportResult {
        if (raw.length > MAX_BYTES) return ImportResult(false, errors = listOf("File too large (max 256 KB)."))
        if (raw.isBlank()) return ImportResult(false, errors = listOf("Empty file."))
        val errors = mutableListOf<String>()
        val element: JsonElement = try {
            json.parseToJsonElement(raw)
        } catch (e: Exception) {
            return ImportResult(false, errors = listOf("Invalid JSON."))
        }
        val obj = element as? JsonObject ?: return ImportResult(false, errors = listOf("Root must be an object."))
        if (obj.containsKey("real_alias") || containsAlias(obj)) {
            errors += "Hidden alias fields are not imported."
        }
        val parsed = try {
            json.decodeFromJsonElement(RosterFile.serializer(), obj)
        } catch (e: Exception) {
            return ImportResult(false, errors = listOf("Could not read roster schema."))
        }
        if (parsed.teams.size !in 1..MAX_TEAMS) errors += "Team count must be 1–$MAX_TEAMS."
        if (parsed.drivers.size !in 1..MAX_DRIVERS) errors += "Driver count must be 1–$MAX_DRIVERS."
        val teams = parsed.teams.mapNotNull { t -> sanitizeTeam(t, errors) }
        val teamIds = teams.map { it.id }.toSet()
        if (teamIds.size != teams.size) errors += "Duplicate team IDs."
        val drivers = parsed.drivers.mapNotNull { d -> sanitizeDriver(d, teamIds, errors) }
        val driverIds = drivers.map { it.id }.toSet()
        if (driverIds.size != drivers.size) errors += "Duplicate driver IDs."
        if (errors.any { it.contains("must be") || it.contains("Invalid") || it.contains("Duplicate") || it.contains("count") }) {
            return ImportResult(false, errors = errors)
        }
        if (teams.isEmpty() || drivers.isEmpty()) return ImportResult(false, errors = errors + "Nothing to import.")
        return ImportResult(true, teams, drivers, errors)
    }

    private fun containsAlias(obj: JsonObject): Boolean {
        obj.forEach { (k, v) ->
            if (k.equals("real_alias", ignoreCase = true) || k.equals("realName", ignoreCase = true)) return true
            if (v is JsonObject && containsAlias(v)) return true
        }
        return false
    }

    private fun sanitizeTeam(t: ImportedTeam, errors: MutableList<String>): TeamTemplate? {
        val id = t.id.trim().uppercase()
        if (!ID.matches(id)) {
            errors += "Invalid team id '$id'."
            return null
        }
        val name = sanitizeName(t.name)
        if (name == null) {
            errors += "Invalid team name."
            return null
        }
        val country = t.country.trim().uppercase()
        if (!CTRY.matches(country)) {
            errors += "Invalid country for $id."
            return null
        }
        fun col(v: String): String {
            val s = if (v.startsWith("#")) v else "#$v"
            return if (HEX.matches(s)) s.uppercase().replace("#", "#") else "#FFFFFF"
        }
        val personality = runCatching { AiPersonality.valueOf(t.personality.trim().uppercase()) }
            .getOrDefault(AiPersonality.OPPORTUNISTIC)
        val goal = runCatching { AiGoal.valueOf(t.goal.trim().uppercase()) }
            .getOrDefault(AiGoal.MIDFIELD)
        return TeamTemplate(
            id = id,
            name = name,
            country = country,
            primary = col(t.primary),
            secondary = col(t.secondary),
            accent = col(t.accent),
            budget = t.budget.coerceIn(40_000_000, 200_000_000),
            hq = t.hq.coerceIn(1, 5),
            aero = t.aero.coerceIn(60, 99),
            chassis = t.chassis.coerceIn(60, 99),
            powerUnit = t.powerUnit.coerceIn(60, 99),
            pit = t.pit.coerceIn(60, 99),
            personality = personality,
            goal = goal,
        )
    }

    private fun sanitizeDriver(d: ImportedDriver, teams: Set<String>, errors: MutableList<String>): DriverTemplate? {
        val id = d.id.trim().uppercase()
        if (!ID.matches(id)) {
            errors += "Invalid driver id '$id'."
            return null
        }
        val name = sanitizeName(d.name) ?: run {
            errors += "Invalid driver name for $id."
            return null
        }
        val teamId = d.teamId.trim().uppercase()
        if (teamId.isNotEmpty() && teamId !in teams) {
            errors += "Driver $id references unknown team $teamId."
            return null
        }
        val country = d.country.trim().uppercase()
        if (!CTRY.matches(country)) {
            errors += "Invalid country for driver $id."
            return null
        }
        return DriverTemplate(
            id = id,
            name = name,
            teamId = teamId,
            country = country,
            pace = d.pace.coerceIn(60, 99),
            raceCraft = d.raceCraft.coerceIn(60, 99),
            smoothness = d.smoothness.coerceIn(60, 99),
            wet = d.wet.coerceIn(60, 99),
            experience = d.experience.coerceIn(50, 99),
            value = d.value.coerceIn(1_000_000, 60_000_000),
            number = d.number.coerceIn(2, 99),
        )
    }

    private fun sanitizeName(raw: String): String? {
        val trimmed = raw.trim().replace(Regex("\\s+"), " ")
        if (trimmed.length !in 2..MAX_NAME) return null
        if (trimmed.any { it.code < 32 || it == '<' || it == '>' || it == '\u0000' }) return null
        return trimmed
    }
}
