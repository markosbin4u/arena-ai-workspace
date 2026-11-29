package com.gymlog.nativeapp.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * سجل مجموعة تدريب محفوظ محليًا.
 * الوزن يُخزّن رقمًا مع وحدة صريحة (kg افتراضيًا) — مطلب من خطة البيانات.
 */
@Entity(
    tableName = "set_logs",
    indices = [Index("exerciseId"), Index("sessionId")],
)
data class SetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: String,
    val exerciseNameAr: String,
    val weightKg: Double,
    val reps: Int,
    val setType: String = SET_TYPE_WORKING,
    val note: String? = null,
    val createdAt: Long,
) {
    companion object {
        const val SET_TYPE_WARMUP = "warmup"
        const val SET_TYPE_WORKING = "working"
    }
}

/** جلسة تدريب: تُنشأ عند أول مجموعة وتُعدَّل عند الإنهاء. */
@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val templateId: String? = null,
    val startedAt: Long,
    val endedAt: Long? = null,
    val note: String? = null,
)

/** تفضيلات محلية بسيطة (وحدة الوزن مثلًا). */
@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey val id: Int = 1,
    val unitSystem: String = "kg",
    val locale: String = "ar",
)
