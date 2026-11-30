package com.gymlog.nativeapp.ui

import com.gymlog.nativeapp.domain.MuscleGroup
import com.gymlog.nativeapp.ui.components.musclesCoveredByMap
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * الخريطة يجب أن تغطي كل العضلات العملية المستخدمة في التمارين،
 * وإلا يصبح بعض المحتوى غير قابل للوصول من الخريطة.
 */
class BodyMapCoverageTest {

    @Test
    fun `map covers every muscle group that has exercises`() {
        val covered = musclesCoveredByMap()
        val missing = MuscleGroup.entries.filterNot { it in covered }
        assertTrue("عضلات غير ممثلة في الخريطة: ${missing.map { it.nameAr }}", missing.isEmpty())
    }
}
