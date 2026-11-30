package com.gymlog.nativeapp.data

import com.gymlog.nativeapp.domain.Difficulty
import com.gymlog.nativeapp.domain.TemplateDay
import com.gymlog.nativeapp.domain.TemplateItem
import com.gymlog.nativeapp.domain.WorkoutTemplate

/**
 * ثلاثة قوالب تدريب جاهزة كما في نطاق MVP:
 * Full Body (يومان)، Upper/Lower (4 أيام)، PPL (قابل للتدوير).
 *
 * الأرقام إرشادية عامة للبالغين الأصحاء، قابلة للتعديل، وليست وصفة شخصية.
 * المجموعات لا تُفرض؛ التطبيق يعرض اقتراحًا ويترك القرار للمستخدم.
 */
object TemplateCatalog {

    val all: List<WorkoutTemplate> = listOf(
        WorkoutTemplate(
            id = "full_body_2",
            nameAr = "جسم كامل — يومان",
            nameEn = "Full Body A/B",
            level = Difficulty.BEGINNER,
            daysPerWeek = 2,
            goalAr = "الصحة العامة والالتزام ببداية بسيطة",
            descriptionAr = "حصة قصيرة تغطي الدفع والسحب والركبة والورك والجذع. مناسبة لمن يبدأ أو وقته محدود.",
            days = listOf(
                TemplateDay(
                    titleAr = "اليوم A",
                    focusAr = "دفع + ركبة + جذع",
                    items = listOf(
                        TemplateItem("goblet_squat", 3, 8, 12, 90),
                        TemplateItem("machine_chest_press", 3, 8, 12, 90),
                        TemplateItem("lat_pulldown_wide", 3, 10, 12, 90),
                        TemplateItem("plank", 3, 20, 40, 60),
                    ),
                ),
                TemplateDay(
                    titleAr = "اليوم B",
                    focusAr = "ورك + سحب + كتف",
                    items = listOf(
                        TemplateItem("hip_thrust", 3, 8, 12, 90),
                        TemplateItem("seated_row", 3, 10, 12, 90),
                        TemplateItem("machine_shoulder_press", 3, 8, 12, 90),
                        TemplateItem("dead_bug", 3, 8, 12, 60),
                    ),
                ),
            ),
        ),
        WorkoutTemplate(
            id = "upper_lower_4",
            nameAr = "علوي/سفلي — 4 أيام",
            nameEn = "Upper / Lower",
            level = Difficulty.INTERMEDIATE,
            daysPerWeek = 4,
            goalAr = "زيادة الحجم التدريبي مع جلسات متوسطة الطول",
            descriptionAr = "أربع حصص: علوي، سفلي، ثم تكرارها. توزّع الحجم على العضلات الرئيسية مرتين أسبوعيًا.",
            days = listOf(
                TemplateDay(
                    titleAr = "علوي 1",
                    focusAr = "دفع أفقي + سحب عمودي",
                    items = listOf(
                        TemplateItem("dumbbell_bench_press", 4, 6, 10, 120),
                        TemplateItem("lat_pulldown_wide", 4, 8, 12, 90),
                        TemplateItem("machine_shoulder_press", 3, 8, 12, 90),
                        TemplateItem("seated_row", 3, 10, 12, 90),
                        TemplateItem("cable_triceps_pushdown", 3, 10, 15, 60),
                        TemplateItem("dumbbell_curl", 3, 10, 15, 60),
                    ),
                ),
                TemplateDay(
                    titleAr = "سفلي 1",
                    focusAr = "سيادة الركبة + الجذع",
                    items = listOf(
                        TemplateItem("leg_press_45", 4, 8, 12, 120),
                        TemplateItem("romanian_deadlift", 3, 8, 10, 120),
                        TemplateItem("leg_extension", 3, 10, 15, 60),
                        TemplateItem("calf_raise_standing", 3, 12, 20, 60),
                        TemplateItem("plank", 3, 30, 45, 60),
                    ),
                ),
                TemplateDay(
                    titleAr = "علوي 2",
                    focusAr = "سحب أفقي + دفع عمودي",
                    items = listOf(
                        TemplateItem("chest_supported_row", 4, 8, 12, 90),
                        TemplateItem("dumbbell_shoulder_press", 4, 8, 12, 90),
                        TemplateItem("pec_deck_fly", 3, 10, 15, 60),
                        TemplateItem("cable_face_pull", 3, 12, 15, 60),
                        TemplateItem("lateral_raise", 3, 12, 20, 60),
                    ),
                ),
                TemplateDay(
                    titleAr = "سفلي 2",
                    focusAr = "سيادة الورك + الألوية",
                    items = listOf(
                        TemplateItem("hip_thrust", 4, 8, 12, 90),
                        TemplateItem("goblet_squat", 3, 10, 12, 90),
                        TemplateItem("lying_leg_curl", 3, 10, 15, 60),
                        TemplateItem("calf_raise_bodyweight", 3, 15, 20, 45),
                        TemplateItem("pallof_press", 3, 10, 12, 60),
                    ),
                ),
            ),
        ),
        WorkoutTemplate(
            id = "ppl_rotating",
            nameAr = "دفع/سحب/أرجل — متناوب",
            nameEn = "Push / Pull / Legs",
            level = Difficulty.ADVANCED,
            daysPerWeek = 6,
            goalAr = "حجم أعلى وتركيز عضلي للمتدرّب ذي الخبرة",
            descriptionAr = "يتكرر الدفع والسحب والأرجل ثم يوم راحة. لا يلزم للمبتدئ؛ التكرار الأسبوعي يعتمد على التعافي والالتزام.",
            days = listOf(
                TemplateDay(
                    titleAr = "دفع",
                    focusAr = "صدر + كتف + ترايسبس",
                    items = listOf(
                        TemplateItem("barbell_bench_press", 4, 5, 8, 150),
                        TemplateItem("incline_machine_press", 3, 8, 12, 90),
                        TemplateItem("lateral_raise", 4, 12, 20, 60),
                        TemplateItem("overhead_triceps_extension", 3, 10, 15, 60),
                        TemplateItem("cable_triceps_pushdown", 3, 10, 15, 60),
                    ),
                ),
                TemplateDay(
                    titleAr = "سحب",
                    focusAr = "ظهر + بايسبس",
                    items = listOf(
                        TemplateItem("barbell_deadlift", 3, 3, 5, 180),
                        TemplateItem("lat_pulldown_close", 4, 8, 12, 90),
                        TemplateItem("one_arm_dumbbell_row", 3, 8, 12, 90),
                        TemplateItem("cable_face_pull", 3, 12, 15, 60),
                        TemplateItem("barbell_curl", 3, 8, 12, 60),
                    ),
                ),
                TemplateDay(
                    titleAr = "أرجل",
                    focusAr = "ركبة + ورك + سمانة",
                    items = listOf(
                        TemplateItem("barbell_squat", 4, 5, 8, 150),
                        TemplateItem("leg_press_45", 3, 10, 12, 120),
                        TemplateItem("seated_leg_curl", 3, 10, 15, 60),
                        TemplateItem("calf_raise_standing", 4, 12, 20, 60),
                        TemplateItem("hanging_knee_raise", 3, 10, 15, 60),
                    ),
                ),
            ),
        ),
    )

    private val byId: Map<String, WorkoutTemplate> = all.associateBy { it.id }

    fun get(id: String): WorkoutTemplate =
        byId[id] ?: error("قالب غير معروف: $id")

    fun forLevel(level: Difficulty): List<WorkoutTemplate> =
        all.filter { it.level == level }
}
