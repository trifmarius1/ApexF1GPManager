package com.apex.gpm26.career

import com.apex.gpm26.model.CareerState
import com.apex.gpm26.model.RaceResultRow
import com.apex.gpm26.sim.toResultRows

fun CareerState.debriefRows(): List<RaceResultRow> {
    weekend?.raceResults?.takeIf { it.isNotEmpty() }?.let { return it.sortedBy { r -> r.position } }
    lastDebrief?.results?.takeIf { it.isNotEmpty() }?.let { return it.sortedBy { r -> r.position } }
    val round = weekend?.round ?: lastDebrief?.round ?: currentRound
    val stored = results.filter { it.round == round }.sortedBy { it.position }
    if (stored.isNotEmpty()) return stored
    return weekend?.race?.toResultRows(round).orEmpty()
}
