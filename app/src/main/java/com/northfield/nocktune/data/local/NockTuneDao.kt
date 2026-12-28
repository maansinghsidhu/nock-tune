package com.northfield.nocktune.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface NockTuneDao {
    @Query("SELECT * FROM bow_setups ORDER BY updatedAtEpochMs DESC")
    fun observeBows(): Flow<List<BowSetupEntity>>

    @Query("SELECT * FROM arrow_builds ORDER BY updatedAtEpochMs DESC")
    fun observeArrows(): Flow<List<ArrowBuildEntity>>

    @Query("SELECT * FROM target_sessions ORDER BY createdAtEpochMs DESC")
    fun observeSessions(): Flow<List<TargetSessionEntity>>

    @Query("SELECT * FROM paper_tune_logs ORDER BY createdAtEpochMs DESC LIMIT 20")
    fun observePaperTuneLogs(): Flow<List<PaperTuneLogEntity>>

    @Upsert
    suspend fun upsertBow(bow: BowSetupEntity)

    @Upsert
    suspend fun upsertBows(bows: List<BowSetupEntity>)

    @Upsert
    suspend fun upsertArrow(arrow: ArrowBuildEntity)

    @Upsert
    suspend fun upsertArrows(arrows: List<ArrowBuildEntity>)

    @Upsert
    suspend fun upsertSession(session: TargetSessionEntity)

    @Upsert
    suspend fun upsertSessions(sessions: List<TargetSessionEntity>)

    @Upsert
    suspend fun upsertPaperTuneLog(log: PaperTuneLogEntity)

    @Query("DELETE FROM arrow_builds WHERE id = :id")
    suspend fun deleteArrowById(id: String)

    @Query("DELETE FROM target_sessions WHERE id = :id")
    suspend fun deleteSessionById(id: String)
}
