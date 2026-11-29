package com.gymlog.nativeapp.domain

/**
 * مجموعات العضلات العملية المستخدمة في خريطة الجسم والتصفية.
 * الأسماء مطابقة لتوصية «قاموس عربي/إنجليزي موحد» في المرجع البحثي.
 */
enum class MuscleGroup(
    val id: String,
    val nameAr: String,
    val nameEn: String,
) {
    CHEST("chest", "الصدر", "Chest"),
    SHOULDERS("shoulders", "الكتف", "Shoulders"),
    BICEPS("biceps", "البايسبس", "Biceps"),
    TRICEPS("triceps", "الترايسبس", "Triceps"),
    FOREARMS("forearms", "الساعد والقبضة", "Forearms & Grip"),
    ABS("abs", "البطن والجذع", "Abs & Core"),
    BACK("back", "الظهر", "Back"),
    LATS("lats", "الظهر العريض", "Lats"),
    TRAPS("traps", "شبه المنحرفة", "Traps"),
    LOWER_BACK("lower_back", "أسفل الظهر", "Lower Back"),
    GLUTES("glutes", "الألوية", "Glutes"),
    QUADS("quads", "الفخذ الأمامي", "Quads"),
    HAMSTRINGS("hamstrings", "أوتار الفخذ", "Hamstrings"),
    ADDUCTORS("adductors", "المقربات", "Adductors"),
    CALVES("calves", "السمانة", "Calves"),
    CARDIO("cardio", "اللياقة القلبية", "Cardio"),
    ;

    companion object {
        fun fromId(id: String): MuscleGroup? = entries.firstOrNull { it.id == id }
    }
}

/** نوع الجهاز/المعدة كما في تصنيف المرجع البحثي. */
enum class EquipmentType(
    val id: String,
    val nameAr: String,
    val nameEn: String,
) {
    SELECTORIZED_MACHINE("selectorized_machine", "جهاز بمكدّس أوزان", "Selectorized machine"),
    PLATE_LOADED("plate_loaded", "جهاز تحميل أقراص", "Plate-loaded machine"),
    CABLE("cable", "كابل", "Cable"),
    BARBELL("barbell", "بار", "Barbell"),
    DUMBBELL("dumbbell", "دمبل", "Dumbbell"),
    BODYWEIGHT("bodyweight", "وزن الجسم", "Bodyweight"),
    SMITH_MACHINE("smith_machine", "آلة سميث", "Smith machine"),
    RESISTANCE_BAND("resistance_band", "شريط مقاومة", "Resistance band"),
    CARDIO_MACHINE("cardio_machine", "جهاز قلبي", "Cardio machine"),
    OTHER("other", "أخرى", "Other"),
    ;

    companion object {
        fun fromId(id: String): EquipmentType? = entries.firstOrNull { it.id == id }
    }
}

/** نمط الحركة — يُستخدم لاقتراح البدائل حين يكون الجهاز مشغولًا. */
enum class MovementPattern(
    val id: String,
    val nameAr: String,
) {
    HORIZONTAL_PUSH("horizontal_push", "دفع أفقي"),
    VERTICAL_PUSH("vertical_push", "دفع عمودي"),
    HORIZONTAL_PULL("horizontal_pull", "سحب أفقي"),
    VERTICAL_PULL("vertical_pull", "سحب عمودي"),
    KNEE_DOMINANT("knee_dominant", "سيادة الركبة"),
    HIP_DOMINANT("hip_dominant", "سيادة الورك"),
    KNEE_FLEXION("knee_flexion", "ثني الركبة"),
    HIP_EXTENSION("hip_extension", "بسط الورك"),
    CALF_RAISE("calf_raise", "رفع الكعب"),
    ELBOW_FLEXION("elbow_flexion", "ثني المرفق"),
    ELBOW_EXTENSION("elbow_extension", "مدّ المرفق"),
    SHOULDER_ABDUCTION("shoulder_abduction", "تبعيد الكتف"),
    CHEST_FLY("chest_fly", "تقريب الذراعين"),
    CORE_ANTI_EXTENSION("core_anti_extension", "ثبات الجذع"),
    CORE_FLEXION("core_flexion", "ثني الجذع"),
    CARRY("carry", "حمل"),
    CARDIO("cardio", "قلبي"),
    ;

    companion object {
        fun fromId(id: String): MovementPattern? = entries.firstOrNull { it.id == id }
    }
}

enum class Difficulty(
    val id: String,
    val nameAr: String,
) {
    BEGINNER("beginner", "مبتدئ"),
    INTERMEDIATE("intermediate", "متوسط"),
    ADVANCED("advanced", "متقدم"),
    ;

    companion object {
        fun fromId(id: String): Difficulty? = entries.firstOrNull { it.id == id }
    }
}

/** دور العضلة في الحركة. الفرق بين «رئيسية» و«مساعدة» مطلب صريح في المتطلبات. */
enum class MuscleRole(
    val id: String,
    val nameAr: String,
) {
    PRIMARY("primary", "استهداف مباشر"),
    SECONDARY("secondary", "عضلة مساعدة"),
    STABILIZER("stabilizer", "عضلة مثبّتة"),
    ;

    companion object {
        fun fromId(id: String): MuscleRole? = entries.firstOrNull { it.id == id }
    }
}

/** عضلة مرتبطة بتمرين مع دورها. */
data class MuscleTarget(
    val muscle: MuscleGroup,
    val role: MuscleRole,
)

/** جهاز أو معدة مع خطوات الضبط والأخطاء الشائعة. */
data class Equipment(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val type: EquipmentType,
    val movementPattern: String,
    val muscleHighlights: List<MuscleGroup>,
    val setupStepsAr: List<String>,
    val commonMistakesAr: List<String>,
    val safetyNoteAr: String,
    val alternativesAr: List<String>,
)

/** تمرين واحد في المكتبة. */
data class Exercise(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val aliases: List<String>,
    val movement: MovementPattern,
    val equipmentId: String,
    val difficulty: Difficulty,
    val muscles: List<MuscleTarget>,
    val setupStepsAr: List<String>,
    val executionStepsAr: List<String>,
    val commonMistakesAr: List<String>,
    val safetyNoteAr: String,
    val alternatives: List<String>,
) {
    val primaryMuscles: List<MuscleGroup>
        get() = muscles.filter { it.role == MuscleRole.PRIMARY }.map { it.muscle }

    val secondaryMuscles: List<MuscleGroup>
        get() = muscles.filter { it.role == MuscleRole.SECONDARY }.map { it.muscle }

    fun roleIn(muscle: MuscleGroup): MuscleRole? =
        muscles.firstOrNull { it.muscle == muscle }?.role

    fun targets(muscle: MuscleGroup): Boolean = muscles.any { it.muscle == muscle }
}
