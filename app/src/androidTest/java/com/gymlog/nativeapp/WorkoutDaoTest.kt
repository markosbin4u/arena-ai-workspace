package com.gymlog.nativeapp

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gymlog.nativeapp.data.local.SetLogEntity
import com.gymlog.nativeapp.data.local.WorkoutDatabase
import com.gymlog.nativeapp.data.local.WorkoutSessionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WorkoutDaoTest {

    private val db = Room.inMemoryDatabaseBuilder(
        ApplicationProvider.getApplicationContext(),
        WorkoutDatabase::class.java,
    ).allowMainThreadQueries().build()

    private val dao = db.workoutDao()

    @After
    fun close() {
        db.close()
    }

    @Test
    fun logSet_persistsAndIsReadable() = runBlocking {
        val sessionId = dao.insertSession(WorkoutSessionEntity(startedAt = 1_000L))
        dao.insertSet(
            SetLogEntity(
                sessionId = sessionId,
                exerciseId = "machine_chest_press",
                exerciseNameAr = "ضغط الصدر بالآلة",
                weightKg = 60.0,
                reps = 10,
                createdAt = 1_100L,
            ),
        )
        val all = dao.observeAllSets().first()
        assertEquals(1, all.size)
        assertEquals("machine_chest_press", all.first().exerciseId)
        assertEquals(60.0, all.first().weightKg, 0.001)
    }

    @Test
    fun activeSession_isReturnedUntilClosed() = runBlocking {
        val id = dao.insertSession(WorkoutSessionEntity(startedAt = 5L))
        assertNotNull(dao.activeSession())
        dao.closeSession(id, endedAt = 10L, note = "انتهت")
        assertNull(dao.activeSession())
    }

    @Test
    fun clearingSetLogs_keepsPreferences() = runBlocking {
        val sessionId = dao.insertSession(WorkoutSessionEntity(startedAt = 1L))
        dao.insertSet(
            SetLogEntity(
                sessionId = sessionId,
                exerciseId = "plank",
                exerciseNameAr = "بلانك",
                weightKg = 0.0,
                reps = 1,
                createdAt = 2L,
            ),
        )
        dao.clearAll()
        assertEquals(0, dao.observeAllSets().first().size)
    }
}
