package com.gymlog.nativeapp.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutStatsTest {

    private fun set(weight: Double, reps: Int) = LoggedSet(
        exerciseId = "x",
        weightKg = weight,
        reps = reps,
        timestamp = 0L,
    )

    @Test
    fun `empty list returns empty stats`() {
        val stats = WorkoutStats.from(emptyList())
        assertEquals(0, stats.sets)
        assertEquals(0.0, stats.volumeKg, 0.001)
    }

    @Test
    fun `sets and volume accumulate correctly`() {
        val stats = WorkoutStats.from(
            listOf(set(60.0, 10), set(60.0, 9), set(62.5, 8)),
        )
        assertEquals(3, stats.sets)
        assertEquals(27, stats.reps)
        assertEquals(1640.0, stats.volumeKg, 0.001)
        assertEquals(62.5, stats.bestWeightKg, 0.001)
    }

    @Test
    fun `bodyweight sets count reps but add no volume`() {
        val stats = WorkoutStats.from(listOf(set(0.0, 20), set(0.0, 15)))
        assertEquals(2, stats.sets)
        assertEquals(35, stats.reps)
        assertEquals(0.0, stats.volumeKg, 0.001)
    }

    @Test
    fun `kg formatting groups thousands`() {
        assertEquals("1,640 كغ", formatKg(1640.0))
        assertEquals("0 كغ", formatKg(0.0))
        assertEquals("998 كغ", formatKg(998.0))
    }

    @Test
    fun `sets formatting is grammatical`() {
        assertEquals("0 عدة", formatSets(0))
        assertEquals("عدة واحدة", formatSets(1))
        assertEquals("عدتان", formatSets(2))
        assertEquals("3 عدات", formatSets(3))
        assertTrue(formatSets(11).contains("11"))
    }
}
