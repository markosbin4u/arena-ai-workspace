package com.gymlog.nativeapp.data

import com.gymlog.nativeapp.domain.MuscleGroup
import com.gymlog.nativeapp.domain.MuscleRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** اختبارات سلامة المحتوى: الروابط والأعداد والنصوص المطلوبة. */
class CatalogIntegrityTest {

    @Test
    fun `equipment catalog has exactly 30 items with unique ids`() {
        val ids = EquipmentCatalog.all.map { it.id }
        assertEquals(30, ids.size)
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `exercise catalog has exactly 60 items with unique ids`() {
        val ids = ExerciseCatalog.all.map { it.id }
        assertEquals(60, ids.size)
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `every exercise points to a known equipment`() {
        ExerciseCatalog.all.forEach { exercise ->
            assertTrue(
                "جهاز غير معروف: ${exercise.equipmentId} في ${exercise.id}",
                EquipmentCatalog.contains(exercise.equipmentId),
            )
        }
    }

    @Test
    fun `every equipment is used by at least one exercise`() {
        val used = ExerciseCatalog.all.map { it.equipmentId }.toSet()
        val unused = EquipmentCatalog.all.map { it.id }.filterNot { it in used }
        assertTrue("أجهزة غير مستخدمة: $unused", unused.isEmpty())
    }

    @Test
    fun `every exercise has at least one primary muscle`() {
        ExerciseCatalog.all.forEach { exercise ->
            assertTrue(
                "تمرين بلا عضلة رئيسية: ${exercise.id}",
                exercise.primaryMuscles.isNotEmpty(),
            )
        }
    }

    @Test
    fun `no muscle is duplicated inside one exercise`() {
        ExerciseCatalog.all.forEach { exercise ->
            val muscles = exercise.muscles.map { it.muscle }
            assertEquals(
                "عضلة مكررة في ${exercise.id}",
                muscles.size,
                muscles.toSet().size,
            )
        }
    }

    @Test
    fun `every exercise has arabic and english names`() {
        ExerciseCatalog.all.forEach { exercise ->
            assertTrue(exercise.nameAr.isNotBlank())
            assertTrue(exercise.nameEn.isNotBlank())
            assertTrue(exercise.nameAr.any { it in '\u0600'..'\u06FF' })
        }
    }

    @Test
    fun `every exercise has guidance and safety text`() {
        ExerciseCatalog.all.forEach { exercise ->
            assertTrue("خطوات ضبط ناقصة: ${exercise.id}", exercise.setupStepsAr.isNotEmpty())
            assertTrue("خطوات أداء ناقصة: ${exercise.id}", exercise.executionStepsAr.isNotEmpty())
            assertTrue("أخطاء شائعة ناقصة: ${exercise.id}", exercise.commonMistakesAr.isNotEmpty())
            assertTrue("تنبيه سلامة ناقص: ${exercise.id}", exercise.safetyNoteAr.isNotBlank())
        }
    }

    @Test
    fun `every declared alternative exists`() {
        ExerciseCatalog.all.forEach { exercise ->
            exercise.alternatives.forEach { alt ->
                assertTrue(
                    "بديل غير موجود: $alt في ${exercise.id}",
                    ExerciseCatalog.contains(alt),
                )
            }
        }
    }

    @Test
    fun `alternativesFor always returns usable exercises`() {
        ExerciseCatalog.all.forEach { exercise ->
            val alternatives = ExerciseCatalog.alternativesFor(exercise.id)
            assertNotNull(alternatives)
            alternatives.forEach { alt ->
                assertTrue(alt.id != exercise.id)
                assertTrue(ExerciseCatalog.contains(alt.id))
            }
        }
    }

    @Test
    fun `every muscle group has at least one exercise`() {
        MuscleGroup.entries.forEach { muscle ->
            val exercises = ExerciseCatalog.exercisesFor(muscle)
            assertTrue("لا تمارين للعضلة: ${muscle.nameAr}", exercises.isNotEmpty())
        }
    }

    @Test
    fun `exercisesFor sorts primary muscles first`() {
        val chestExercises = ExerciseCatalog.exercisesFor(MuscleGroup.CHEST)
        val firstNonPrimaryIndex = chestExercises.indexOfFirst {
            it.roleIn(MuscleGroup.CHEST) != MuscleRole.PRIMARY
        }
        val lastPrimaryIndex = chestExercises.indexOfLast {
            it.roleIn(MuscleGroup.CHEST) == MuscleRole.PRIMARY
        }
        assertTrue(firstNonPrimaryIndex == -1 || lastPrimaryIndex < firstNonPrimaryIndex)
    }

    @Test
    fun `templates reference only existing exercises`() {
        TemplateCatalog.all.forEach { template ->
            template.days.forEach { day ->
                day.items.forEach { item ->
                    assertTrue(
                        "تمرين غير موجود في القالب ${template.id}: ${item.exerciseId}",
                        ExerciseCatalog.contains(item.exerciseId),
                    )
                    assertTrue(item.sets > 0)
                    assertTrue(item.repMin > 0 && item.repMax >= item.repMin)
                }
            }
        }
    }

    @Test
    fun `templates cover the three required splits`() {
        val ids = TemplateCatalog.all.map { it.id }.toSet()
        assertTrue(ids.containsAll(setOf("full_body_2", "upper_lower_4", "ppl_rotating")))
    }

    @Test
    fun `content avoids absolute medical claims`() {
        val forbidden = listOf("يعالج", "يشخّص", "يعزل الصدر تمامًا")
        val texts = ExerciseCatalog.all.flatMap { ex ->
            listOf(ex.safetyNoteAr, ex.nameAr) + ex.executionStepsAr + ex.commonMistakesAr
        } + EquipmentCatalog.all.map { it.safetyNoteAr }
        texts.forEach { text ->
            forbidden.forEach { word ->
                assertTrue(
                    "عبارة غير مسموحة «$word» في: $text",
                    !text.contains(word),
                )
            }
        }
    }
}
