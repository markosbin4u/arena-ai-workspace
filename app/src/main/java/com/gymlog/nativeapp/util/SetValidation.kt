package com.gymlog.nativeapp.util

/** تحقق مشترك بين الواجهة والاختبارات من مدخلات المجموعة. */
object SetValidation {

    const val MAX_WEIGHT_KG = 1_000.0
    const val MAX_REPS = 500

    /**
     * يعيد رسالة خطأ عربية عند مدخل غير صالح، أو null عند القبول.
     * يقبل الوزن صفرًا (وزن الجسم) ولكنه يرفض السالب.
     */
    fun validate(weightKg: Double, reps: Int): String? = when {
        weightKg.isNaN() || weightKg.isInfinite() -> "قيمة الوزن غير صالحة."
        weightKg < 0 -> "الوزن لا يكون سالبًا."
        weightKg > MAX_WEIGHT_KG -> "الوزن أكبر من الحد المسموح."
        reps <= 0 -> "التكرارات يجب أن تكون أكبر من صفر."
        reps > MAX_REPS -> "عدد التكرارات مرتفع بشكل غير معقول."
        else -> null
    }
}
