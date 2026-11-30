package com.gymlog.nativeapp.data

import com.gymlog.nativeapp.util.SetValidation
import com.gymlog.nativeapp.util.WeightUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SetValidationTest {

    @Test
    fun `valid values pass`() {
        assertNull(SetValidation.validate(80.0, 8))
        assertNull(SetValidation.validate(0.0, 20)) // وزن الجسم مسموح
    }

    @Test
    fun `negative weight rejected`() {
        assertNotNull(SetValidation.validate(-1.0, 10))
    }

    @Test
    fun `zero reps rejected`() {
        assertNotNull(SetValidation.validate(50.0, 0))
    }

    @Test
    fun `absurd weight rejected`() {
        assertNotNull(SetValidation.validate(5_000.0, 5))
    }

    @Test
    fun `nan rejected`() {
        assertNotNull(SetValidation.validate(Double.NaN, 5))
    }

    @Test
    fun `pounds conversion round trip`() {
        val kg = 100.0
        val lb = WeightUnit.LB.fromKilograms(kg)
        assertEquals(220.46, lb, 0.01)
        assertEquals(kg, WeightUnit.LB.toKilograms(lb), 0.0001)
    }

    @Test
    fun `formatting keeps one decimal at most`() {
        assertEquals("42.5 كغ", WeightUnit.KG.format(42.5))
        assertEquals("40 كغ", WeightUnit.KG.format(40.0))
    }
}
