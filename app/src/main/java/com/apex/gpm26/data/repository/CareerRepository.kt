package com.apex.gpm26.data.repository

import com.apex.gpm26.career.SaveCodec
import com.apex.gpm26.data.db.CalendarEntity
import com.apex.gpm26.data.db.DriverEntity
import com.apex.gpm26.data.db.FacilityEntity
import com.apex.gpm26.data.db.PowerUnitEntity
import com.apex.gpm26.data.db.ResultEntity
import com.apex.gpm26.data.db.SaveDao
import com.apex.gpm26.data.db.SaveMetaEntity
import com.apex.gpm26.data.db.SponsorEntity
import com.apex.gpm26.data.db.TeamEntity
import com.apex.gpm26.model.CareerState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CareerRepository(private val dao: SaveDao) {

    suspend fun load(): CareerState? = withContext(Dispatchers.IO) {
        val meta = dao.latest() ?: return@withContext null
        runCatching { SaveCodec.decode(meta.json) }.getOrNull()
    }

    suspend fun save(state: CareerState) = withContext(Dispatchers.IO) {
        val json = SaveCodec.encode(state)
        dao.upsert(
            SaveMetaEntity(
                careerId = state.careerId,
                json = json,
                currentRound = state.currentRound,
                seasonYear = state.seasonYear,
                lastSaved = state.lastSavedAt,
                playerTeamId = state.playerTeamId,
            ),
        )
        dao.upsertTeams(
            state.teams.map {
                TeamEntity(it.id, it.name, "${it.primary}|${it.secondary}|${it.accent}", it.budget, it.hqLevel, it.aero, it.chassis, it.powerUnit, it.pit)
            },
        )
        dao.upsertDrivers(
            state.drivers.map {
                DriverEntity(it.id, it.teamId, it.name, it.salary, it.contractYears, it.points, it.pace, it.raceCraft, it.smoothness, it.wet, it.experience)
            },
        )
        dao.upsertPu(
            state.powerUnits.map {
                PowerUnitEntity(it.id, it.teamId, it.driverId, it.iceHealth, it.turboHealth, it.mguKHealth, it.esHealth, it.iceCount, it.turboCount, it.mguKCount, it.esCount)
            },
        )
        dao.upsertCalendar(
            state.calendar.map { CalendarEntity(it.round, it.circuitId, if (it.completed) 1 else 0) },
        )
        dao.upsertResults(
            state.results.map {
                ResultEntity("${it.round}_${it.driverId}", it.round, it.driverId, it.position, it.points, if (it.fastestLap) 1 else 0)
            },
        )
        dao.upsertFacilities(
            state.teams.flatMap { t ->
                listOf(
                    FacilityEntity("${t.id}_HQ", t.id, "HQ", t.facilities.hq),
                    FacilityEntity("${t.id}_PIT", t.id, "PIT_CREW", t.facilities.pitCrew),
                    FacilityEntity("${t.id}_WT", t.id, "WIND_TUNNEL", t.facilities.windTunnel),
                    FacilityEntity("${t.id}_SIM", t.id, "SIMULATOR", t.facilities.simulator),
                )
            },
        )
        dao.upsertSponsors(
            state.teams.flatMap { t ->
                t.sponsors.map { s ->
                    SponsorEntity("${t.id}_${s.id}", t.id, s.id, s.perRace, "podium=${s.podiumBonus};win=${s.winBonus}")
                }
            },
        )
    }

    suspend fun deleteAll() = withContext(Dispatchers.IO) {
        dao.clearMeta()
        dao.clearTeams()
        dao.clearDrivers()
        dao.clearPu()
        dao.clearCalendar()
        dao.clearResults()
        dao.clearFacilities()
        dao.clearSponsors()
    }
}
