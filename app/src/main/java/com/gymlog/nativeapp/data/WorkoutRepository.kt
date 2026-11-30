package com.gymlog.nativeapp.data

import com.gymlog.nativeapp.data.local.SetLogEntity
import com.gymlog.nativeapp.data.local.UserPreferencesEntity
import com.gymlog.nativeapp.data.local.WorkoutDao
import com.gymlog.nativeapp.data.local.WorkoutSessionEntity
import com.gymlog.nativeapp.domain.LoggedSet
import com.gymlog.nativeapp.domain.WorkoutStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * مستودع واحد للسجل والجلسات والتفضيلات. كل الكتابات محلية فورًا (offline-first).
 */
class WorkoutRepository(private val dao: WorkoutDao) {

    val allSets: Flow<List<LoggedSet>> =
        dao.observeAllSets().map { list -> list.map { it.toDomain() } }

    val preferences: Flow<UserPreferencesEntity?> = dao.observePreferences()

    fun lastSetFor(exerciseId: String): Flow<SetLogEntity?> = dao.observeLastSet(exerciseId)

    fun historyFor(exerciseId: String): Flow<List<SetLogEntity>> = dao.observeHistory(exerciseId)

    /** إجمالي العدات والكيلو لتمرين عبر كل السجلات. */
    fun statsFor(exerciseId: String): Flow<WorkoutStats> =
        dao.observeHistory(exerciseId).map { logs ->
            WorkoutStats.from(logs.map { it.toDomain() })
        }

    /**
     * يحفظ مجموعة في الجلسة المفتوحة، وينشئ جلسة جديدة إذا لم توجد.
     * يعيد معرّف السجل المحفوظ.
     */
    suspend fun logSet(
        exerciseId: String,
        exerciseNameAr: String,
        weightKg: Double,
        reps: Int,
        note: String?,
        now: Long = System.currentTimeMillis(),
    ): Long {
        val sessionId = dao.activeSession()?.id
            ?: dao.insertSession(
                WorkoutSessionEntity(
                    startedAt = now,
                ),
            )
        return dao.insertSet(
            SetLogEntity(
                sessionId = sessionId,
                exerciseId = exerciseId,
                exerciseNameAr = exerciseNameAr,
                weightKg = weightKg,
                reps = reps,
                note = note,
                createdAt = now,
            ),
        )
    }

    suspend fun closeActiveSession(note: String?, now: Long = System.currentTimeMillis()) {
        val session = dao.activeSession() ?: return
        dao.closeSession(session.id, now, note)
    }

    suspend fun deleteSet(id: Long) = dao.deleteSet(id)

    suspend fun clearAll() = dao.clearAll()

    suspend fun saveUnitSystem(unit: String) {
        dao.savePreferences(UserPreferencesEntity(unitSystem = unit))
    }

    private fun SetLogEntity.toDomain() = LoggedSet(
        exerciseId = exerciseId,
        weightKg = weightKg,
        reps = reps,
        timestamp = createdAt,
        note = note,
    )
}
