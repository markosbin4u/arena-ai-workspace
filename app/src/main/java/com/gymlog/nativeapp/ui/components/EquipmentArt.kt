package com.gymlog.nativeapp.ui.components

import androidx.annotation.DrawableRes
import com.gymlog.nativeapp.R

/**
 * سجل صور الأجهزة.
 *
 * الصور **أصول أصلية مُنتجة لهذا المشروع** (صالة داكنة بإضاءة حمراء)،
 * لا صور مسروقة من مواقع مثل ACE أو ExRx أو متاجر الأجهزة.
 * أي جهاز بلا صورة جاهزة يسقط تلقائيًا إلى رسم متجهي داخل الكود.
 */
object EquipmentArt {

    private val photos: Map<String, Int> = mapOf(
        "chest_press_machine" to R.drawable.eq_chest_press_machine,
        "pec_deck" to R.drawable.eq_pec_deck,
        "incline_chest_press_machine" to R.drawable.eq_incline_chest_press_machine,
        "shoulder_press_machine" to R.drawable.eq_shoulder_press_machine,
        "lateral_raise_machine" to R.drawable.eq_lateral_raise_machine,
        "reverse_pec_deck" to R.drawable.eq_reverse_pec_deck,
        "lat_pulldown" to R.drawable.eq_lat_pulldown,
        "assisted_pullup" to R.drawable.eq_assisted_pullup,
        "seated_row_machine" to R.drawable.eq_seated_row_machine,
    )

    @DrawableRes
    fun photoFor(equipmentId: String): Int? = photos[equipmentId]

    fun hasPhoto(equipmentId: String): Boolean = photos.containsKey(equipmentId)

    /** عدد الأجهزة التي عندها صورة أصلية حتى الآن. */
    val photoCount: Int get() = photos.size
}
