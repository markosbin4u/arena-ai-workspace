package com.gymlog.nativeapp.domain

/**
 * قالب تدريبي جاهز (Full Body / Upper-Lower / PPL) — قابل للتصنيف من الواجهة.
 * المجموعات ونطاقات التكرارات إرشادية عامة للبالغين الأصحاء وليست وصفة شخصية.
 */
data class WorkoutTemplate(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val level: Difficulty,
    val daysPerWeek: Int,
    val goalAr: String,
    val descriptionAr: String,
    val days: List<TemplateDay>,
)

data class TemplateDay(
    val titleAr: String,
    val focusAr: String,
    val items: List<TemplateItem>,
)

data class TemplateItem(
    val exerciseId: String,
    val sets: Int,
    val repMin: Int,
    val repMax: Int,
    val restSeconds: Int,
)

/** جلسة مسجّلة في السجل. */
data class LoggedSet(
    val exerciseId: String,
    val weightKg: Double,
    val reps: Int,
    val timestamp: Long,
    val note: String? = null,
)

/** آخر أداء لتمرين، يُعرض في بطاقة التمرين. */
data class LastPerformance(
    val weightKg: Double,
    val reps: Int,
    val timestamp: Long,
)
