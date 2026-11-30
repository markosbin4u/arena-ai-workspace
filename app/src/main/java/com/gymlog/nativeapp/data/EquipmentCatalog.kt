package com.gymlog.nativeapp.data

import com.gymlog.nativeapp.domain.Equipment
import com.gymlog.nativeapp.domain.EquipmentType
import com.gymlog.nativeapp.domain.MuscleGroup

/**
 * معجم الأجهزة التأسيسي: 30 جهازًا/معدة.
 *
 * المصدر التحريري: docs/gym_sports_research_ar.md (قسم 2).
 * الأعضاء المذكورة هي «المشاركة غالبًا» وليست ضمانًا لعزل عضلة.
 * وسائط الواجهة: صور Pexels (ترخيص مجاني للاستخدام التجاري) بعد معالجة لونية محلية؛
 * لا صور من متاجر الأجهزة ولا من ACE/ExRx. راجع `ui/components/EquipmentArt.kt`.
 */
object EquipmentCatalog {

    val all: List<Equipment> = listOf(
        Equipment(
            id = "chest_press_machine",
            nameAr = "جهاز ضغط الصدر",
            nameEn = "Chest Press Machine",
            type = EquipmentType.SELECTORIZED_MACHINE,
            movementPattern = "horizontal_push",
            muscleHighlights = listOf(MuscleGroup.CHEST, MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS),
            setupStepsAr = listOf(
                "اضبط ارتفاع المقعد حتى تصبح المقابض قرب منتصف الصدر.",
                "اختر حملًا خفيفًا للتجربة الأولى وتأكد من حركة الذراع بلا عوائق.",
            ),
            commonMistakesAr = listOf(
                "مقعد مرتفع أو منخفض جدًا فيتغير مسار الدفع.",
                "قفل المرفقين بعنف أو رفع الظهر عن المسند.",
            ),
            safetyNoteAr = "أوقف المجموعة عند ألم في الكتف أو الصدر.",
            alternativesAr = listOf("ضغط دمبل مستلقٍ", "تمرين الضغط الأرضي"),
        ),
        Equipment(
            id = "pec_deck",
            nameAr = "جهاز تفتيح الصدر",
            nameEn = "Pec Deck / Chest Fly Machine",
            type = EquipmentType.SELECTORIZED_MACHINE,
            movementPattern = "chest_fly",
            muscleHighlights = listOf(MuscleGroup.CHEST),
            setupStepsAr = listOf(
                "اضبط المقعد بحيث يكون محور الذراع قرب مستوى الكتف.",
                "اضبط مدى الفتح على وضع مريح قبل زيادة الحمل.",
            ),
            commonMistakesAr = listOf(
                "فتح الذراعين خلف حد مريح للكتف.",
                "استخدام وزن يدفع للتأرجح بدل التحكم.",
            ),
            safetyNoteAr = "المدى الواسع جدًا قد يضغط على الكتف؛ اختر مدى بلا ألم.",
            alternativesAr = listOf("تفتيح كابل", "تفتيح دمبل بمدى مريح"),
        ),
        Equipment(
            id = "incline_chest_press_machine",
            nameAr = "جهاز ضغط صدر مائل",
            nameEn = "Incline Chest Press Machine",
            type = EquipmentType.PLATE_LOADED,
            movementPattern = "horizontal_push",
            muscleHighlights = listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS),
            setupStepsAr = listOf(
                "اضبط زاوية المقعد والمقابض حسب تصميم الجهاز.",
                "اضبط مسند القدمين إن وُجد لتحافظ على ثبات الحوض.",
            ),
            commonMistakesAr = listOf(
                "رفع الكتفين نحو الأذنين أثناء الدفع.",
                "تقويس أسفل الظهر لزيادة الحمل.",
            ),
            safetyNoteAr = "لا تزيد الحمل قبل التحكم الكامل في نطاق الحركة.",
            alternativesAr = listOf("ضغط دمبل مائل", "ضغط الصدر المستوي"),
        ),
        Equipment(
            id = "shoulder_press_machine",
            nameAr = "جهاز ضغط الكتف",
            nameEn = "Shoulder Press Machine",
            type = EquipmentType.SELECTORIZED_MACHINE,
            movementPattern = "vertical_push",
            muscleHighlights = listOf(MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS),
            setupStepsAr = listOf(
                "اضبط المقعد ليصل المقبض قرب مستوى الكتف.",
                "جرّب المدى قبل التحميل؛ بعض أجهزة الضغط العمودي لها مسار ثابت.",
            ),
            commonMistakesAr = listOf(
                "مدى نزول مؤلم أو أعلى من مرونة الكتف.",
                "رفع الكتفين وتقصير المدى.",
            ),
            safetyNoteAr = "توقف عند أي ألم حاد في الكتف.",
            alternativesAr = listOf("ضغط دمبل جالس", "ضغط الكتف بالكابل"),
        ),
        Equipment(
            id = "lateral_raise_machine",
            nameAr = "جهاز الرفرفة الجانبية",
            nameEn = "Lateral Raise Machine",
            type = EquipmentType.SELECTORIZED_MACHINE,
            movementPattern = "shoulder_abduction",
            muscleHighlights = listOf(MuscleGroup.SHOULDERS),
            setupStepsAr = listOf(
                "اضبط المقعد والوسائد حتى يكون الكتف محاذيًا لمحور الجهاز.",
                "ابدأ بأخف حمل لتعويد المسار.",
            ),
            commonMistakesAr = listOf(
                "استخدام حمل ثقيل يرفع الكتفين والجذع.",
                "رفع أعلى من مستوى مريح للكتف.",
            ),
            safetyNoteAr = "الرفرفة تنفع بحمل خفيف وتحكم؛ الألم يعني تخفيف الحمل.",
            alternativesAr = listOf("رفرفة دمبل", "رفرفة كابل"),
        ),
        Equipment(
            id = "reverse_pec_deck",
            nameAr = "جهاز الرفرفة الخلفية",
            nameEn = "Reverse Pec Deck",
            type = EquipmentType.SELECTORIZED_MACHINE,
            movementPattern = "horizontal_pull",
            muscleHighlights = listOf(MuscleGroup.SHOULDERS, MuscleGroup.BACK),
            setupStepsAr = listOf(
                "اضبط المقعد بحيث تكون المقابض أمام الصدر.",
                "اضبط محور الذراع على وضع مريح.",
            ),
            commonMistakesAr = listOf(
                "ثني المرفق كثيرًا فتصبح الحركة تجديفًا.",
                "رفع الكتفين أو استخدام زخم.",
            ),
            safetyNoteAr = "حافظ على رقبة محايدة وتجنب دفع الكتف للأمام.",
            alternativesAr = listOf("سحب الوجه بالكابل", "رفرفة دمبل منحنية"),
        ),
        Equipment(
            id = "lat_pulldown",
            nameAr = "جهاز السحب العلوي",
            nameEn = "Lat Pulldown",
            type = EquipmentType.SELECTORIZED_MACHINE,
            movementPattern = "vertical_pull",
            muscleHighlights = listOf(MuscleGroup.LATS, MuscleGroup.BICEPS),
            setupStepsAr = listOf(
                "اضبط وسادة الفخذ لتثبيت الساقين.",
                "اختر قبضة مريحة؛ القبضة الواسعة أو المتوسطة تغيّر الإحساس لا صحة الحركة.",
            ),
            commonMistakesAr = listOf(
                "السحب خلف الرقبة.",
                "التأرجح بالجذع لسحب وزن أكبر.",
            ),
            safetyNoteAr = "اسحب أمام الجسم باتجاه أعلى الصدر.",
            alternativesAr = listOf("العقلة المساعدة", "سحب مطاطي"),
        ),
        Equipment(
            id = "assisted_pullup",
            nameAr = "جهاز العقلة المساعدة",
            nameEn = "Assisted Pull-up Machine",
            type = EquipmentType.SELECTORIZED_MACHINE,
            movementPattern = "vertical_pull",
            muscleHighlights = listOf(MuscleGroup.LATS, MuscleGroup.BICEPS),
            setupStepsAr = listOf(
                "اضبط مقدار المساعدة (الوزن الأكبر = مساعدة أكبر).",
                "أمسك المقابض بقبضة ثابتة قبل الصعود.",
            ),
            commonMistakesAr = listOf(
                "تغيير المساعدة في منتصف المجموعة دون سبب.",
                "التأرجح أو دفع الركبة بقوة.",
            ),
            safetyNoteAr = "النزول بتحكم أهم من عدد التكرارات.",
            alternativesAr = listOf("السحب العلوي", "سحب مطاطي"),
        ),
        Equipment(
            id = "seated_row_machine",
            nameAr = "جهاز التجديف الجالس",
            nameEn = "Seated Cable Row",
            type = EquipmentType.CABLE,
            movementPattern = "horizontal_pull",
            muscleHighlights = listOf(MuscleGroup.BACK, MuscleGroup.LATS, MuscleGroup.BICEPS),
            setupStepsAr = listOf(
                "اضبط القدمين والمقعد بحيث يبدأ الظهر مستقيمًا.",
                "اختر مقبضًا مناسبًا (ضيق/واسع) قبل البدء.",
            ),
            commonMistakesAr = listOf(
                "تقويس أسفل الظهر عند الرجوع.",
                "السحب بالجذع بدل الذراعين والظهر.",
            ),
            safetyNoteAr = "حافظ على الجذع ثابتًا وتوقف عند ألم أسفل الظهر.",
            alternativesAr = listOf("تجديف مدعوم بالصدر", "تجديف دمبل"),
        ),
        Equipment(
            id = "chest_supported_row",
            nameAr = "تجديف مدعوم بالصدر",
            nameEn = "Chest-Supported Row",
            type = EquipmentType.PLATE_LOADED,
            movementPattern = "horizontal_pull",
            muscleHighlights = listOf(MuscleGroup.BACK, MuscleGroup.LATS),
            setupStepsAr = listOf(
                "اضبط مسند الصدر والمقعد ليبقى الصدر ملتصقًا.",
                "اختر القبضة التي تناسب هدفك.",
            ),
            commonMistakesAr = listOf(
                "ابتعاد الصدر عن المسند لرفع حمل أكبر.",
                "رفع الكتفين نحو الأذنين.",
            ),
            safetyNoteAr = "المسند يقلل عمل الجذع؛ لا تستخدمه لزيادة حمل تفقده التحكم.",
            alternativesAr = listOf("التجديف الجالس", "تجديف كابل"),
        ),
        Equipment(
            id = "cable_crossover",
            nameAr = "جهاز الكابل المتقاطع",
            nameEn = "Cable Crossover / Functional Trainer",
            type = EquipmentType.CABLE,
            movementPattern = "chest_fly",
            muscleHighlights = listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS),
            setupStepsAr = listOf(
                "اختر ارتفاع البكرة والمقبض المناسب للحركة.",
                "ثبّت وقفتك وخطوتك قبل الشد.",
            ),
            commonMistakesAr = listOf(
                "شد الكابل بزخم بدل تحكم.",
                "تجاوز مدى الكتف المريح.",
            ),
            safetyNoteAr = "تأكد من ثبات المشبك والمقبض قبل كل مجموعة.",
            alternativesAr = listOf("تفتيح دمبل", "شريط مقاومة"),
        ),
        Equipment(
            id = "leg_press",
            nameAr = "جهاز ضغط الأرجل",
            nameEn = "Leg Press / 45° Leg Press",
            type = EquipmentType.PLATE_LOADED,
            movementPattern = "knee_dominant",
            muscleHighlights = listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES),
            setupStepsAr = listOf(
                "اضبط المقعد بحيث يبقى أسفل الظهر والحوض على المسند.",
                "ضع القدمين بعرض الكتفين على المنصة.",
            ),
            commonMistakesAr = listOf(
                "النزول بعمق يرفع الحوض عن المسند.",
                "قفل الركبتين بعنف في نهاية الدفع.",
            ),
            safetyNoteAr = "لا تدفع بمدى يسبب ألمًا في الركبة أو أسفل الظهر.",
            alternativesAr = listOf("هاك سكوات", "سكوات بالدمبل"),
        ),
        Equipment(
            id = "hack_squat",
            nameAr = "جهاز الهاك سكوات",
            nameEn = "Hack Squat Machine",
            type = EquipmentType.PLATE_LOADED,
            movementPattern = "knee_dominant",
            muscleHighlights = listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES),
            setupStepsAr = listOf(
                "اضبط مسند الكتفين وموضع القدمين على المنصة.",
                "جرّب المدى دون أوزان للتأكد من راحة الركبة.",
            ),
            commonMistakesAr = listOf(
                "رفع الكعبين أو تدوير الركبة للداخل.",
                "النزول السريع حتى يرتطم الوزن.",
            ),
            safetyNoteAr = "استخدم أقفال الأمان واضبط المدى بحسب راحتك.",
            alternativesAr = listOf("ضغط الأرجل", "سكوات سميث"),
        ),
        Equipment(
            id = "leg_extension",
            nameAr = "جهاز تمديد الركبة",
            nameEn = "Leg Extension Machine",
            type = EquipmentType.SELECTORIZED_MACHINE,
            movementPattern = "knee_dominant",
            muscleHighlights = listOf(MuscleGroup.QUADS),
            setupStepsAr = listOf(
                "اضبط الوسادة على الجزء السفلي من الساق.",
                "حاذِ محور الركبة مع محور الجهاز.",
            ),
            commonMistakesAr = listOf(
                "إعداد محور خاطئ.",
                "رفع الوزن باندفاع أو بسط بعنف.",
            ),
            safetyNoteAr = "خفّف الوزن عند أي إحساس غير مريح في الركبة.",
            alternativesAr = listOf("سكوات بمدى محدود", "اندفاع ثابت"),
        ),
        Equipment(
            id = "seated_leg_curl",
            nameAr = "جهاز ثني الركبة جالسًا",
            nameEn = "Seated Leg Curl",
            type = EquipmentType.SELECTORIZED_MACHINE,
            movementPattern = "knee_flexion",
            muscleHighlights = listOf(MuscleGroup.HAMSTRINGS),
            setupStepsAr = listOf(
                "اضبط محور الركبة ووسادة الساق.",
                "ثبّت الحوض على المقعد قبل البدء.",
            ),
            commonMistakesAr = listOf(
                "رفع الحوض أثناء الثني.",
                "الاندفاع في الإرجاع.",
            ),
            safetyNoteAr = "أوقف المجموعة عند تقلص مؤلم أو شد.",
            alternativesAr = listOf("ثني الركبة مستلقيًا", "رفع الورك الروماني"),
        ),
        Equipment(
            id = "lying_leg_curl",
            nameAr = "جهاز ثني الركبة مستلقيًا",
            nameEn = "Lying Leg Curl",
            type = EquipmentType.SELECTORIZED_MACHINE,
            movementPattern = "knee_flexion",
            muscleHighlights = listOf(MuscleGroup.HAMSTRINGS),
            setupStepsAr = listOf(
                "اضبط الوسادة على أعلى السمانة بعيدًا عن مفصل الركبة.",
                "ثبّت الجسم على المقعد.",
            ),
            commonMistakesAr = listOf(
                "تقويس أسفل الظهر لدفع الوزن.",
                "الارتداد السريع.",
            ),
            safetyNoteAr = "خفّف الحمل إذا ارتفع الحوض عن المقعد.",
            alternativesAr = listOf("ثني الركبة جالسًا", "جسر الألوية"),
        ),
        Equipment(
            id = "hip_thrust_machine",
            nameAr = "جهاز دفع الورك",
            nameEn = "Hip Thrust Machine",
            type = EquipmentType.PLATE_LOADED,
            movementPattern = "hip_extension",
            muscleHighlights = listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS),
            setupStepsAr = listOf(
                "اضبط مسند الظهر وموضع القدمين.",
                "ثبّت الجسم عند بداية الحركة.",
            ),
            commonMistakesAr = listOf(
                "فرط تقويس أسفل الظهر في النهاية.",
                "رفع القدمين أو دفع الركبة للداخل.",
            ),
            safetyNoteAr = "أوقف الحركة عند ضغط في أسفل الظهر.",
            alternativesAr = listOf("جسر الألوية", "دفع الورك بالبار"),
        ),
        Equipment(
            id = "hip_abduction_machine",
            nameAr = "جهاز تبعيد الورك",
            nameEn = "Hip Abduction Machine",
            type = EquipmentType.SELECTORIZED_MACHINE,
            movementPattern = "hip_extension",
            muscleHighlights = listOf(MuscleGroup.GLUTES),
            setupStepsAr = listOf(
                "اضبط وضع الجلوس والوسادات على الفخذين.",
                "ابدأ بمدى صغير ثم وسّعه إن كان مريحًا.",
            ),
            commonMistakesAr = listOf(
                "فتح بمدى واسع يزعج الورك.",
                "استخدام زخم بوزن كبير.",
            ),
            safetyNoteAr = "الحركة مساعدة ولا تغني عن تمارين الألوية الأساسية.",
            alternativesAr = listOf("مشي جانبي بالمطاط", "جسر الألوية"),
        ),
        Equipment(
            id = "calf_raise_machine",
            nameAr = "جهاز السمانة واقفًا",
            nameEn = "Standing Calf Raise Machine",
            type = EquipmentType.SELECTORIZED_MACHINE,
            movementPattern = "calf_raise",
            muscleHighlights = listOf(MuscleGroup.CALVES),
            setupStepsAr = listOf(
                "اضبط وسادة الكتفين بحيث ترتاح على الكتف دون ضغط الرقبة.",
                "ضع مقدمة القدم على المنصة للسماح بمدى كامل.",
            ),
            commonMistakesAr = listOf(
                "ارتداد سريع بلا تحكم.",
                "مدى غير مريح في الكاحل.",
            ),
            safetyNoteAr = "حافظ على ثبات القدم وتجنب النزول السريع.",
            alternativesAr = listOf("رفع الكعب بوزن الجسم", "رفع الكعب بالدمبل"),
        ),
        Equipment(
            id = "back_extension_bench",
            nameAr = "جهاز/مقعد تمديد الظهر",
            nameEn = "Back Extension Bench",
            type = EquipmentType.OTHER,
            movementPattern = "hip_dominant",
            muscleHighlights = listOf(MuscleGroup.LOWER_BACK, MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS),
            setupStepsAr = listOf(
                "اضبط الوسادة أسفل الورك مباشرة.",
                "ثبّت القدمين وابدأ بمدى صغير.",
            ),
            commonMistakesAr = listOf(
                "فرط مد أسفل الظهر في النهاية.",
                "النزول السريع.",
            ),
            safetyNoteAr = "الحركة من الورك لا من تقويس الظهر؛ أوقفها عند ألم.",
            alternativesAr = listOf("hip hinge خفيف", "جسر الألوية"),
        ),
        Equipment(
            id = "preacher_curl_machine",
            nameAr = "جهاز البايسبس (بريتشر)",
            nameEn = "Preacher Curl Machine",
            type = EquipmentType.SELECTORIZED_MACHINE,
            movementPattern = "elbow_flexion",
            muscleHighlights = listOf(MuscleGroup.BICEPS, MuscleGroup.FOREARMS),
            setupStepsAr = listOf(
                "اضبط المقعد بحيث يستقر الإبط على الوسادة دون ضغط.",
                "اختر حملًا يسمح بالنزول المتحكم به.",
            ),
            commonMistakesAr = listOf(
                "بسط المرفق كاملًا بسرعة.",
                "رفع الكتفين أو الارتكاز على الوسادة بقوة.",
            ),
            safetyNoteAr = "المرفق مستقر؛ توقف عند شد في مقدمة المرفق.",
            alternativesAr = listOf("بايسبس دمبل", "بايسبس كابل"),
        ),
        Equipment(
            id = "smith_machine",
            nameAr = "آلة سميث",
            nameEn = "Smith Machine",
            type = EquipmentType.SMITH_MACHINE,
            movementPattern = "knee_dominant",
            muscleHighlights = listOf(MuscleGroup.QUADS, MuscleGroup.CHEST, MuscleGroup.SHOULDERS),
            setupStepsAr = listOf(
                "اضبط أقفال الأمان على ارتفاع مناسب.",
                "اضبط موضع المقعد والقدمين قبل تحميل البار.",
            ),
            commonMistakesAr = listOf(
                "افتراض أن المسار الثابت يناسب كل جسم.",
                "نسيان تفعيل أقفال الأمان.",
            ),
            safetyNoteAr = "اختبر كيفية الفك والإرجاع قبل التمرين.",
            alternativesAr = listOf("سكوات بالبار", "ضغط دمبل"),
        ),
        Equipment(
            id = "power_rack",
            nameAr = "قفص القرفصاء وحامل البار",
            nameEn = "Power Rack / Squat Rack",
            type = EquipmentType.BARBELL,
            movementPattern = "knee_dominant",
            muscleHighlights = listOf(MuscleGroup.QUADS, MuscleGroup.GLUTES, MuscleGroup.BACK),
            setupStepsAr = listOf(
                "اضبط أذرع الأمان على ارتفاع يحمي بالبار عند الفشل.",
                "اضبط ارتفاع الشماعات لبداية مريحة.",
            ),
            commonMistakesAr = listOf(
                "التدريب داخل القفص دون أذرع أمان.",
                "بداية غير مستقرة للبار.",
            ),
            safetyNoteAr = "لا تتمرن بحدود قصوى دون مساند أو مراقب.",
            alternativesAr = listOf("آلة سميث", "سكوات بالدمبل"),
        ),
        Equipment(
            id = "flat_bench",
            nameAr = "مقعد التمرين",
            nameEn = "Flat / Adjustable Bench",
            type = EquipmentType.BARBELL,
            movementPattern = "horizontal_push",
            muscleHighlights = listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS),
            setupStepsAr = listOf(
                "ثبّت المقعد وتأكد من ثبات القوائم.",
                "جرّب الزاوية أو الوضع قبل تحميل الوزن.",
            ),
            commonMistakesAr = listOf(
                "استخدام أوزان عالية دون مساند.",
                "وضع الرأس في زاوية غير مريحة.",
            ),
            safetyNoteAr = "عند الحمل العالي استخدم حواجز أمان أو مراقبًا.",
            alternativesAr = listOf("آلة ضغط الصدر", "ضغط دمبل خفيف"),
        ),
        Equipment(
            id = "dumbbell_rack",
            nameAr = "رف الدمبل",
            nameEn = "Dumbbell Rack",
            type = EquipmentType.DUMBBELL,
            movementPattern = "carry",
            muscleHighlights = listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS, MuscleGroup.BICEPS),
            setupStepsAr = listOf(
                "اختر وزنًا يمكن التحكم به من البداية.",
                "أعد الدمبل إلى الرف بعد الانتهاء مباشرة.",
            ),
            commonMistakesAr = listOf(
                "أخذ وزن ثقيل دون تعليم المسار.",
                "ترك الدمبل في ممر الحركة.",
            ),
            safetyNoteAr = "حافظ على مساحة آمنة حول الرف.",
            alternativesAr = listOf("آلة مناسبة", "شريط مقاومة"),
        ),
        Equipment(
            id = "pullup_bar",
            nameAr = "عقلة",
            nameEn = "Pull-up Bar",
            type = EquipmentType.BODYWEIGHT,
            movementPattern = "vertical_pull",
            muscleHighlights = listOf(MuscleGroup.LATS, MuscleGroup.BICEPS),
            setupStepsAr = listOf(
                "تأكد من تثبيت البار قبل الاستخدام.",
                "ابدأ بقبضة أمامية بعرض مريح.",
            ),
            commonMistakesAr = listOf(
                "التأرجح لرفع الجسم.",
                "انخفاض غير متحكم به.",
            ),
            safetyNoteAr = "إذا لم تستطع الصعود بتحكم فاستخدم مساعدة بدل التكرارات الناقصة.",
            alternativesAr = listOf("العقلة المساعدة", "السحب العلوي"),
        ),
        Equipment(
            id = "ab_crunch_machine",
            nameAr = "جهاز البطن",
            nameEn = "Ab Crunch Machine",
            type = EquipmentType.SELECTORIZED_MACHINE,
            movementPattern = "core_flexion",
            muscleHighlights = listOf(MuscleGroup.ABS),
            setupStepsAr = listOf(
                "اضبط المقعد ومسند الصدر على ارتفاع مريح.",
                "ابدأ بمدى صغير.",
            ),
            commonMistakesAr = listOf(
                "السحب بالرقبة أو مضاعفة الانثناء.",
                "استخدام زخم في النزول.",
            ),
            safetyNoteAr = "أوقف الحركة عند ألم في الرقبة أو أسفل الظهر.",
            alternativesAr = listOf("بلانك", "كرنش أرضي بمدى مريح"),
        ),
        Equipment(
            id = "treadmill",
            nameAr = "المشاية",
            nameEn = "Treadmill",
            type = EquipmentType.CARDIO_MACHINE,
            movementPattern = "cardio",
            muscleHighlights = listOf(MuscleGroup.CARDIO, MuscleGroup.QUADS, MuscleGroup.CALVES),
            setupStepsAr = listOf(
                "ابدأ بسرعة منخفضة ثم ارفعها تدريجيًا.",
                "استخدم مقبض الأمان إن وُجد.",
            ),
            commonMistakesAr = listOf(
                "بدء سريع دون إحماء.",
                "زيادة الميلان بسرعة مع فقدان الاتزان.",
            ),
            safetyNoteAr = "أوقف الجهاز عند الدوار أو ضيق النفس غير المعتاد.",
            alternativesAr = listOf("المشي خارجًا", "الدراجة الثابتة"),
        ),
        Equipment(
            id = "stationary_bike",
            nameAr = "الدراجة الثابتة",
            nameEn = "Stationary Bike",
            type = EquipmentType.CARDIO_MACHINE,
            movementPattern = "cardio",
            muscleHighlights = listOf(MuscleGroup.CARDIO, MuscleGroup.QUADS),
            setupStepsAr = listOf(
                "اضبط ارتفاع المقعد بحيث تبقى الركبة منحنية قليلًا في آخر الحركة.",
                "أدخل سرعة ومقاومة منخفضة أولًا.",
            ),
            commonMistakesAr = listOf(
                "مقعد منخفض جدًا يضغط الركبة.",
                "مقاومة عالية جدًا من البداية.",
            ),
            safetyNoteAr = "أوقف التمرين عند ألم الركبة أو الدوار.",
            alternativesAr = listOf("المشاية", "المشي خارجًا"),
        ),
        Equipment(
            id = "bodyweight_floor",
            nameAr = "وزن الجسم ومساحة أرضية",
            nameEn = "Bodyweight / Floor Space",
            type = EquipmentType.BODYWEIGHT,
            movementPattern = "core_anti_extension",
            muscleHighlights = listOf(MuscleGroup.ABS, MuscleGroup.CHEST, MuscleGroup.QUADS),
            setupStepsAr = listOf(
                "تأكد من خلو المساحة حولك.",
                "استخدم سجادة إن توفرت لراحة الظهر والركبتين.",
            ),
            commonMistakesAr = listOf(
                "التدريب على سطح ينزلق.",
                "الاستمرار رغم انهيار الوضعية.",
            ),
            safetyNoteAr = "أوقف المجموعة عند انهيار التقنية أو ألم حاد.",
            alternativesAr = listOf("آلة مناسبة", "شريط مقاومة"),
        ),
    )

    private val byId: Map<String, Equipment> = all.associateBy { it.id }

    fun get(id: String): Equipment =
        byId[id] ?: error("جهاز غير معروف في المكتبة: $id")

    fun contains(id: String): Boolean = byId.containsKey(id)
}
