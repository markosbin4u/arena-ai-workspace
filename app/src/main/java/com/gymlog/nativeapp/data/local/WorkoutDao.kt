package com.gymlog.nativeapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    // ---- Sessions ----

    @Insert
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Query("UPDATE workout_sessions SET endedAt = :endedAt, note = :note WHERE id = :sessionId")
    suspend fun closeSession(sessionId: Long, endedAt: Long, note: String?)

    @Query("SELECT * FROM workout_sessions WHERE endedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    suspend fun activeSession(): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions WHERE endedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    fun observeActiveSession(): Flow<WorkoutSessionEntity?>

    // ---- Set logs ----

    @Insert
    suspend fun insertSet(log: SetLogEntity): Long

    @Query("SELECT * FROM set_logs ORDER BY createdAt DESC")
    fun observeAllSets(): Flow<List<SetLogEntity>>

    @Query("SELECT * FROM set_logs WHERE exerciseId = :exerciseId ORDER BY createdAt DESC LIMIT 1")
    fun observeLastSet(exerciseId: String): Flow<SetLogEntity?>

    @Query("SELECT * FROM set_logs WHERE exerciseId = :exerciseId ORDER BY createdAt DESC")
    fun observeHistory(exerciseId: String): Flow<List<SetLogEntity>>

    @Query("SELECT * FROM set_logs WHERE sessionId = :sessionId ORDER BY createdAt ASC")
    fun observeSessionSets(sessionId: Long): Flow<List<SetLogEntity>>

    @Query("SELECT * FROM set_logs ORDER BY createdAt DESC")
    suspend fun allSets(): List<SetLogEntity>

    @Query("DELETE FROM set_logs WHERE id = :id")
    suspend fun deleteSet(id: Long)

    @Query("DELETE FROM set_logs")
    suspend fun clearAll()

    // ---- Preferences ----

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePreferences(prefs: UserPreferencesEntity)

    @Query("SELECT * FROM user_preferences WHERE id = 1")
    fun observePreferences(): Flow<UserPreferencesEntity?>
}
