package com.gymlog.nativeapp.ui.components

import androidx.annotation.DrawableRes
import com.gymlog.nativeapp.R

/**
 * سجل صور الأجهزة.
 *
 * الصور فوتوغرافية حقيقية من **Pexels** (ترخيص Pexels: مجاني للاستخدام التجاري
 * دون إسناد إلزامي)، عُولجت محليًا إلى تدرّج داكن/قرمزي ليطابق هوية التطبيق.
 * لم تُستخدم صور من متاجر الأجهزة أو من ACE/ExRx أو أي أصل محمي بعلامة مائية.
 * أي معرّف بلا صورة يسقط تلقائيًا إلى رسم متجهي داخل الكود (`MachineIllustration`).
 */
object EquipmentArt {

    private val photos: Map<String, Int> = mapOf(
        "chest_press_machine" to R.drawable.eq_chest_press_machine,
        "pec_deck" to R.drawable.eq_pec_deck,
        "incline_chest_press_machine" to R.drawable.eq_incline_chest_press_machine,
        "cable_crossover" to R.drawable.eq_cable_crossover,
        "shoulder_press_machine" to R.drawable.eq_shoulder_press_machine,
        "lateral_raise_machine" to R.drawable.eq_lateral_raise_machine,
        "reverse_pec_deck" to R.drawable.eq_reverse_pec_deck,
        "lat_pulldown" to R.drawable.eq_lat_pulldown,
        "assisted_pullup" to R.drawable.eq_assisted_pullup,
        "seated_row_machine" to R.drawable.eq_seated_row_machine,
        "pullup_bar" to R.drawable.eq_pullup_bar,
        "leg_press" to R.drawable.eq_leg_press,
        "hack_squat" to R.drawable.eq_hack_squat,
        "smith_machine" to R.drawable.eq_smith_machine,
        "leg_extension" to R.drawable.eq_leg_extension,
        "seated_leg_curl" to R.drawable.eq_seated_leg_curl,
        "lying_leg_curl" to R.drawable.eq_lying_leg_curl,
        "hip_thrust_machine" to R.drawable.eq_hip_thrust_machine,
        "hip_abduction_machine" to R.drawable.eq_hip_abduction_machine,
        "calf_raise_machine" to R.drawable.eq_calf_raise_machine,
        "back_extension_bench" to R.drawable.eq_back_extension_bench,
        "preacher_curl_machine" to R.drawable.eq_preacher_curl_machine,
        "flat_bench" to R.drawable.eq_flat_bench,
        "power_rack" to R.drawable.eq_power_rack,
        "dumbbell_rack" to R.drawable.eq_dumbbell_rack,
        "ab_crunch_machine" to R.drawable.eq_ab_crunch_machine,
        "treadmill" to R.drawable.eq_treadmill,
        "stationary_bike" to R.drawable.eq_stationary_bike,
        "chest_supported_row" to R.drawable.eq_chest_supported_row,
        "bodyweight_floor" to R.drawable.eq_bodyweight_floor,
    )

    @DrawableRes
    fun photoFor(equipmentId: String): Int? = photos[equipmentId]

    fun hasPhoto(equipmentId: String): Boolean = photos.containsKey(equipmentId)

    /** عدد الأجهزة التي عندها صورة أصلية حتى الآن. */
    val photoCount: Int get() = photos.size
}
