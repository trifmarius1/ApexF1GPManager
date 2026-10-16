package com.apex.gpm26.data.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase

@Entity(tableName = "save_meta")
data class SaveMetaEntity(
    @PrimaryKey val careerId: String,
    val json: String,
    val currentRound: Int,
    val seasonYear: Int,
    val lastSaved: Long,
    val playerTeamId: String,
)

@Entity(tableName = "teams")
data class TeamEntity(
    @PrimaryKey val teamId: String,
    val name: String,
    val colors: String,
    val budget: Long,
    val hqLevel: Int,
    val aero: Int,
    val chassis: Int,
    val powerUnit: Int,
    val pit: Int,
)

@Entity(tableName = "drivers")
data class DriverEntity(
    @PrimaryKey val driverId: String,
    val teamId: String,
    val name: String,
    val salary: Long,
    val contractYears: Int,
    val points: Int,
    val pace: Int,
    val raceCraft: Int,
    val smoothness: Int,
    val wet: Int,
    val experience: Int,
)

@Entity(tableName = "power_units")
data class PowerUnitEntity(
    @PrimaryKey val puId: String,
    val teamId: String,
    val driverId: String,
    val iceHealth: Double,
    val turboHealth: Double,
    val mguKHealth: Double,
    val esHealth: Double,
    val iceCount: Int,
    val turboCount: Int,
    val mguKCount: Int,
    val esCount: Int,
)

@Entity(tableName = "season_calendar")
data class CalendarEntity(
    @PrimaryKey val round: Int,
    val circuitId: String,
    val isCompleted: Int,
)

@Entity(tableName = "race_results")
data class ResultEntity(
    @PrimaryKey val id: String,
    val round: Int,
    val driverId: String,
    val position: Int,
    val points: Int,
    val fastestLap: Int,
)

@Entity(tableName = "facilities")
data class FacilityEntity(
    @PrimaryKey val id: String,
    val teamId: String,
    val facilityType: String,
    val level: Int,
)

@Entity(tableName = "sponsors")
data class SponsorEntity(
    @PrimaryKey val id: String,
    val teamId: String,
    val sponsorId: String,
    val income: Long,
    val bonusConditions: String,
)

@Dao
interface SaveDao {
    @Query("SELECT * FROM save_meta LIMIT 1")
    suspend fun latest(): SaveMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(meta: SaveMetaEntity)

    @Query("DELETE FROM save_meta")
    suspend fun clearMeta()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTeams(rows: List<TeamEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDrivers(rows: List<DriverEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPu(rows: List<PowerUnitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCalendar(rows: List<CalendarEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertResults(rows: List<ResultEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFacilities(rows: List<FacilityEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSponsors(rows: List<SponsorEntity>)

    @Query("DELETE FROM teams")
    suspend fun clearTeams()

    @Query("DELETE FROM drivers")
    suspend fun clearDrivers()

    @Query("DELETE FROM power_units")
    suspend fun clearPu()

    @Query("DELETE FROM season_calendar")
    suspend fun clearCalendar()

    @Query("DELETE FROM race_results")
    suspend fun clearResults()

    @Query("DELETE FROM facilities")
    suspend fun clearFacilities()

    @Query("DELETE FROM sponsors")
    suspend fun clearSponsors()
}

@Database(
    entities = [
        SaveMetaEntity::class, TeamEntity::class, DriverEntity::class, PowerUnitEntity::class,
        CalendarEntity::class, ResultEntity::class, FacilityEntity::class, SponsorEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class ApexDatabase : RoomDatabase() {
    abstract fun saveDao(): SaveDao
}
