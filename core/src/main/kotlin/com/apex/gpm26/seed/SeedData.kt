package com.apex.gpm26.seed

import com.apex.gpm26.model.AiGoal
import com.apex.gpm26.model.AiPersonality
import com.apex.gpm26.model.Circuit
import com.apex.gpm26.model.DriverTemplate
import com.apex.gpm26.model.TeamTemplate
import com.apex.gpm26.model.TrackPoint

/**
 * Authoritative default roster from Master Specification v2.0.
 *
 * Legal hardening (user requirement): spec labels that still contained
 * third-party marks or real-person names were rewritten for default content.
 * IDs, colours, budgets and performance ratings are unchanged. Circuit titles
 * are original geographic descriptors carrying the spec numbers 1:1.
 *
 * real_alias is intentionally absent. Community imports may supply custom
 * names, which become the displayed names — never a hidden real-world alias.
 */
object SeedData {

    val teams: List<TeamTemplate> = listOf(
        TeamTemplate("TM_PAP", "Papaya Racing Team", "GBR", "#FF8000", "#000000", "#47C7FC", 135_000_000, 5, 92, 91, 90, 89, AiPersonality.OPPORTUNISTIC, AiGoal.TITLE_CHALLENGE),
        TeamTemplate("TM_SCI", "Scuderia Corsa Italia", "ITA", "#E80020", "#FFF200", "#000000", 135_000_000, 5, 91, 90, 92, 86, AiPersonality.AGGRESSIVE, AiGoal.TITLE_CHALLENGE),
        TeamTemplate("TM_RBD", "Ridge Peak Dynamics", "AUT", "#001A30", "#CC1E4A", "#FFD700", 135_000_000, 5, 93, 92, 88, 95, AiPersonality.AGGRESSIVE, AiGoal.TITLE_CHALLENGE),
        TeamTemplate("TM_SAM", "Silver Lance Motorsport", "GER", "#00D2BE", "#C0C0C0", "#000000", 135_000_000, 5, 90, 89, 93, 88, AiPersonality.TECHNICAL, AiGoal.TITLE_CHALLENGE),
        TeamTemplate("TM_BRG", "British Racing Green GP", "GBR", "#006F62", "#CEDC00", "#FFFFFF", 135_000_000, 4, 87, 86, 89, 84, AiPersonality.OPPORTUNISTIC, AiGoal.TITLE_CHALLENGE),
        TeamTemplate("TM_BAR", "Bleu Azur Racing", "FRA", "#0090FF", "#FF87BC", "#000000", 120_000_000, 4, 83, 82, 86, 82, AiPersonality.OPPORTUNISTIC, AiGoal.MIDFIELD),
        TeamTemplate("TM_ASH", "American Speedworks", "USA", "#B6BAB8", "#E10600", "#000000", 115_000_000, 3, 82, 81, 87, 83, AiPersonality.CONSERVATIVE, AiGoal.MIDFIELD),
        TeamTemplate("TM_FTG", "Faenza Toros GP", "ITA", "#1634CB", "#FFFFFF", "#CC1E4A", 118_000_000, 3, 81, 82, 88, 85, AiPersonality.AGGRESSIVE, AiGoal.MIDFIELD),
        TeamTemplate("TM_GHR", "Grove Heritage Racing", "GBR", "#005AFF", "#00A0DE", "#000000", 120_000_000, 3, 80, 80, 89, 86, AiPersonality.TECHNICAL, AiGoal.MIDFIELD),
        TeamTemplate("TM_IFR", "Ingolstadt Factory Racing", "GER", "#C4001A", "#000000", "#8A8D8F", 135_000_000, 4, 84, 83, 85, 80, AiPersonality.TECHNICAL, AiGoal.MIDFIELD),
        TeamTemplate("TM_DGP", "Detroit Grand Prix Team", "USA", "#C99700", "#1A1A1A", "#FFFFFF", 125_000_000, 3, 78, 79, 86, 78, AiPersonality.CONSERVATIVE, AiGoal.SURVIVAL),
    )

    val drivers: List<DriverTemplate> = listOf(
        DriverTemplate("DRV_LNO", "Landon Norris", "TM_PAP", "GBR", 95, 93, 91, 90, 88, 32_000_000, 21),
        DriverTemplate("DRV_OPI", "Oscar Piastro", "TM_PAP", "AUS", 93, 92, 90, 88, 80, 26_000_000, 32),
        DriverTemplate("DRV_CLE", "Carlo Leclair", "TM_SCI", "MCO", 96, 91, 87, 89, 90, 34_000_000, 7),
        DriverTemplate("DRV_LHA", "Lewis Hampton", "TM_SCI", "GBR", 94, 96, 94, 97, 99, 36_000_000, 8),
        DriverTemplate("DRV_MVE", "Maxim Verstraete", "TM_RBD", "NED", 97, 97, 92, 98, 94, 45_000_000, 9),
        DriverTemplate("DRV_IHA", "Isaac Hajar", "TM_RBD", "FRA", 84, 83, 81, 82, 72, 9_000_000, 22),
        DriverTemplate("DRV_GRO", "George Rossell", "TM_SAM", "GBR", 93, 91, 89, 91, 88, 25_000_000, 17),
        DriverTemplate("DRV_KAN", "Kimi Antonino", "TM_SAM", "ITA", 90, 86, 84, 85, 70, 14_000_000, 28),
        DriverTemplate("DRV_FAL", "Fernand Alvarez", "TM_BRG", "ESP", 92, 97, 94, 95, 100, 22_000_000, 19),
        DriverTemplate("DRV_LST", "Lance Sterling", "TM_BRG", "CAN", 81, 80, 79, 88, 89, 10_000_000, 33),
        DriverTemplate("DRV_PGA", "Pierre Gaslier", "TM_BAR", "FRA", 86, 87, 85, 86, 89, 15_000_000, 24),
        DriverTemplate("DRV_FCO", "Franco Coloma", "TM_BAR", "ARG", 84, 85, 82, 83, 74, 11_000_000, 29),
        DriverTemplate("DRV_EOC", "Esteban Oconnor", "TM_ASH", "FRA", 85, 86, 83, 88, 89, 13_000_000, 26),
        DriverTemplate("DRV_OBE", "Ollie Brennan", "TM_ASH", "GBR", 85, 84, 82, 84, 73, 10_000_000, 38),
        DriverTemplate("DRV_LLA", "Liam Larsen", "TM_FTG", "NZL", 85, 84, 83, 85, 76, 11_000_000, 39),
        DriverTemplate("DRV_ALI", "Arvid Lindholm", "TM_FTG", "GBR", 82, 80, 79, 80, 68, 7_000_000, 41),
        DriverTemplate("DRV_CSA", "Carlos Sanchez", "TM_GHR", "ESP", 90, 92, 91, 88, 92, 24_000_000, 15),
        DriverTemplate("DRV_AAL", "Alex Albion", "TM_GHR", "THA", 87, 88, 87, 86, 87, 16_000_000, 20),
        DriverTemplate("DRV_NHU", "Nico Hollenberg", "TM_IFR", "GER", 86, 87, 88, 87, 93, 12_000_000, 25),
        DriverTemplate("DRV_GBO", "Gabriel Boretto", "TM_IFR", "BRA", 83, 82, 80, 81, 71, 8_000_000, 35),
        DriverTemplate("DRV_VBO", "Valter Boman", "TM_DGP", "FIN", 85, 86, 89, 86, 94, 11_000_000, 42),
        DriverTemplate("DRV_SPE", "Serj Peralta", "TM_DGP", "MEX", 84, 88, 92, 85, 95, 12_000_000, 13),
    )

    val freeAgents: List<DriverTemplate> = listOf(
        DriverTemplate("DRV_NVA", "Nova Arquette", "", "FRA", 81, 82, 84, 80, 66, 6_000_000, 51),
        DriverTemplate("DRV_KRE", "Kenji Sato", "", "JPN", 83, 81, 80, 86, 70, 7_500_000, 52),
        DriverTemplate("DRV_MDU", "Mira Duvall", "", "CAN", 80, 84, 88, 83, 64, 5_500_000, 53),
        DriverTemplate("DRV_RZH", "Rafael Zhou", "", "CHN", 82, 79, 81, 78, 62, 6_800_000, 54),
        DriverTemplate("DRV_TWI", "Theo Winters", "", "GBR", 79, 83, 85, 81, 90, 4_200_000, 56),
    )

    val circuits: List<Circuit> = listOf(
        c(1, "CR_PPH", "Port Phillip Circuit", "Port Phillip", "AUS", 58, 5.278, 2, 3, 20, 18, 3, 5, 0.018, 32.0, false),
        c(2, "CR_YZT", "Yangtze International", "Yangtze", "CHN", 56, 5.451, 4, 3, 22, 24, 2, 4, 0.016, 28.0, false),
        c(3, "CR_ISE", "Ise Grand Circuit", "Ise", "JPN", 53, 5.807, 5, 5, 22, 32, 1, 3, 0.015, 24.0, false),
        c(4, "CR_SKR", "Sakhir Desert Circuit", "Sakhir", "BHR", 57, 5.412, 5, 4, 23, 4, 1, 3, 0.022, 38.0, false),
        c(5, "CR_RSC", "Red Sea Corniche", "Corniche", "KSA", 50, 6.174, 2, 4, 21, 2, 3, 5, 0.020, 34.0, true),
        c(6, "CR_BSC", "Biscayne Autodrome", "Biscayne", "USA", 57, 5.412, 3, 3, 21, 22, 2, 4, 0.014, 33.0, true),
        c(7, "CR_SLI", "Saint Lawrence Isle", "St Lawrence", "CAN", 70, 4.361, 3, 3, 20, 28, 3, 5, 0.013, 22.0, false),
        c(8, "CR_RVH", "Riviera Harbour Circuit", "Riviera", "MCO", 78, 3.337, 1, 2, 25, 15, 4, 6, 0.011, 26.0, true),
        c(9, "CR_CAT", "Catalunya Grand Circuit", "Catalunya", "ESP", 66, 4.657, 4, 4, 22, 12, 1, 3, 0.017, 30.0, false),
        c(10, "CR_STY", "Styrian Mountain Ring", "Styria", "AUT", 71, 4.318, 3, 4, 20, 30, 3, 5, 0.016, 23.0, false),
        c(11, "CR_NTH", "Northampton GP Circuit", "Northampton", "GBR", 52, 5.891, 5, 5, 21, 38, 1, 3, 0.014, 18.0, false),
        c(12, "CR_ARD", "Ardennes Grand Circuit", "Ardennes", "BEL", 44, 7.004, 4, 4, 24, 46, 2, 4, 0.012, 16.0, false),
        c(13, "CR_BUD", "Budapest Ring", "Budapest", "HUN", 70, 4.381, 3, 3, 21, 16, 3, 5, 0.017, 31.0, false),
        c(14, "CR_NSC", "North Sea Circuit", "North Sea", "NED", 72, 4.259, 4, 4, 21, 34, 1, 3, 0.013, 19.0, false),
        c(15, "CR_LMB", "Lombardy Park Circuit", "Lombardy", "ITA", 53, 5.793, 2, 3, 24, 14, 3, 5, 0.019, 29.0, false),
        c(16, "CR_MAD", "Madrid Capital Circuit", "Madrid", "ESP", 60, 5.474, 2, 3, 22, 10, 2, 4, 0.016, 32.0, true),
        c(17, "CR_CSP", "Caspian City Circuit", "Caspian", "AZE", 51, 6.003, 1, 2, 21, 6, 3, 5, 0.015, 28.0, true),
        c(18, "CR_LCS", "Lion City Street Circuit", "Lion City", "SGP", 62, 4.940, 3, 3, 29, 36, 3, 5, 0.010, 31.0, true),
        c(19, "CR_TXH", "Texas Hill Circuit", "Texas Hill", "USA", 56, 5.513, 4, 4, 22, 18, 2, 4, 0.018, 30.0, false),
        c(20, "CR_MXP", "Mexico Plateau Autodrome", "Plateau", "MEX", 71, 4.304, 2, 2, 22, 15, 3, 5, 0.014, 24.0, false),
        c(21, "CR_SPO", "Sao Paulo Autodrome", "Sao Paulo", "BRA", 71, 4.309, 4, 4, 21, 42, 2, 4, 0.013, 26.0, false),
        c(22, "CR_NVD", "Nevada Strip Circuit", "Nevada", "USA", 50, 6.201, 1, 2, 22, 5, 3, 5, 0.019, 18.0, true),
        c(23, "CR_QDS", "Qatar Desert Circuit", "Qatar", "QAT", 57, 5.419, 5, 5, 24, 3, 1, 3, 0.021, 36.0, false),
        c(24, "CR_EMR", "Emirates Marina Circuit", "Marina", "UAE", 58, 5.281, 3, 3, 23, 2, 3, 5, 0.020, 30.0, false),
    )

    val fictionalSponsors: List<Triple<String, String, Long>> = listOf(
        Triple("SP_VTX", "Vertex Energy", 4_200_000),
        Triple("SP_NMB", "Nimbus Systems", 3_600_000),
        Triple("SP_HLX", "Helix Compounds", 3_100_000),
        Triple("SP_PLR", "Polar Lubricants", 2_800_000),
        Triple("SP_QNT", "Quanta Semiconductors", 5_000_000),
        Triple("SP_NST", "Northstar Logistics", 2_400_000),
        Triple("SP_LMN", "Lumen Displays", 2_200_000),
        Triple("SP_CSD", "Cascade Hydration", 1_800_000),
        Triple("SP_IRN", "Ironclad Mutual", 1_600_000),
        Triple("SP_SLR", "Solara Photovoltaics", 2_000_000),
        Triple("SP_ORB", "Orbital Composites", 3_400_000),
        Triple("SP_KAI", "Kaizen Robotics", 2_700_000),
    )

    fun team(id: String): TeamTemplate = teams.first { it.id == id }
    fun driver(id: String): DriverTemplate = drivers.first { it.id == id }
    fun circuit(round: Int): Circuit = circuits.first { it.round == round }
    fun circuitById(id: String): Circuit = circuits.first { it.id == id }

    fun annualSalary(value: Long): Long = (value * 38 / 100).coerceAtLeast(1_800_000)

    private fun c(
        round: Int,
        id: String,
        name: String,
        shortName: String,
        country: String,
        laps: Int,
        length: Double,
        overtake: Int,
        grip: Int,
        pit: Int,
        rain: Int,
        tyreFrom: Int,
        tyreTo: Int,
        drainage: Double,
        temp: Double,
        street: Boolean,
    ): Circuit {
        val speed = when {
            street && length < 4.0 -> 155.0
            street -> 185.0
            length > 6.5 -> 232.0
            else -> 208.0 + (5 - overtake) * 3.5
        }
        val ref = length / speed * 3600.0
        return Circuit(
            round = round,
            id = id,
            name = name,
            shortName = shortName,
            country = country,
            laps = laps,
            lengthKm = length,
            overtakeDifficulty = overtake,
            grip = grip,
            pitLoss = pit,
            rainChance = rain,
            tyreFrom = tyreFrom,
            tyreTo = tyreTo,
            drainage = drainage,
            refLapSeconds = ref,
            trackTempBase = temp,
            isStreet = street,
            outline = TrackLayouts.outline(round, street),
        )
    }
}
