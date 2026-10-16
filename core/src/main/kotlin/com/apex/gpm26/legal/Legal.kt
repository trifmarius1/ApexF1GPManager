package com.apex.gpm26.legal

object Legal {
    const val APP_NAME = "Apex Grand Prix Manager 2026"
    const val SHORT_NAME = "AGPM-26"
    const val STORE_CATEGORY = "Simulation / Sports"
    const val CONTENT_RATING = "Everyone"

    const val DISCLAIMER =
        "Apex Grand Prix Manager 2026 is a fictional motorsport management " +
            "simulation. It is not affiliated with, endorsed by, or connected to " +
            "Formula One, the FIA, Liberty Media, any Formula One team, driver, or " +
            "sponsor. All names, liveries, and events are original creations or " +
            "used descriptively."

    const val PRIVACY =
        "This game collects no personal information. All career data, rosters, " +
            "and settings stay on this device. Optional notifications are used only " +
            "for local race reminders you enable yourself."

    /**
     * Names that still contained third-party trademarks in the authoring spec
     * were replaced before shipping. IDs, colours, and ratings are unchanged.
     */
    val trademarkSubstitutions: Map<String, String> = mapOf(
        "TM_RBD" to "Ridge Peak Dynamics",
        "TM_SAM" to "Silver Lance Motorsport",
        "TM_BAR" to "Bleu Azur Racing",
        "TM_ASH" to "American Speedworks",
        "TM_IFR" to "Ingolstadt Factory Racing",
        "RND_10" to "Styrian Mountain Ring",
        "DRV_CLE" to "Carlo Leclair",
        "DRV_FCO" to "Franco Coloma",
        "DRV_OBE" to "Ollie Brennan",
        "DRV_LLA" to "Liam Larsen",
        "DRV_ALI" to "Arvid Lindholm",
        "DRV_GBO" to "Gabriel Boretto",
        "DRV_VBO" to "Valter Boman",
        "DRV_SPE" to "Serj Peralta",
    )
}
