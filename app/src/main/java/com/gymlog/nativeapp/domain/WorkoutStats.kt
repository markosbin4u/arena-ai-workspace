package com.gymlog.nativeapp.domain

/**
 * ملخّص عمل تدريبي: كم عدة (sets) وكم كيلو (volume) اشتغلت.
 *
 * الحجم = الوزن × التكرارات لكل مجموعة، ويُجمع. هذا مقياس تدريبي شائع
 * (حجم الحمل) وليس مقياسًا لحرق السعرات أو لنمو العضلات.
 */
data class WorkoutStats(
    val sets: Int = 0,
    val reps: Int = 0,
    val volumeKg: Double = 0.0,
    val bestWeightKg: Double = 0.0,
) {
    companion object {
        val Empty = WorkoutStats()

        fun from(entries: List<LoggedSet>): WorkoutStats {
            if (entries.isEmpty()) return Empty
            var sets = 0
            var reps = 0
            var volume = 0.0
            var best = 0.0
            entries.forEach { set ->
                sets += 1
                reps += set.reps
                volume += set.weightKg * set.reps
                if (set.weightKg > best) best = set.weightKg
            }
            return WorkoutStats(
                sets = sets,
                reps = reps,
                volumeKg = volume,
                bestWeightKg = best,
            )
        }
    }
}

/** تنسيق رقم الكيلو بشكل مختصر: 1,240 كغ */
fun formatKg(value: Double): String {
    val rounded = kotlin.math.round(value).toLong()
    val text = rounded.toString()
    val withSeparators = buildString {
        text.forEachIndexed { index, char ->
            if (index > 0 && (text.length - index) % 3 == 0) append(',')
            append(char)
        }
    }
    return "$withSeparators كغ"
}

/** 3 عدات / عدة واحدة بالعربية. */
fun formatSets(count: Int): String = when (count) {
    0 -> "0 عدة"
    1 -> "عدة واحدة"
    2 -> "عدتان"
    in 3..10 -> "$count عدات"
    else -> "$count عدة"
}
