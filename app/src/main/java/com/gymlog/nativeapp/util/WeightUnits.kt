package com.gymlog.nativeapp.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.roundToInt

/**
 * وحدة الوزن المفضلة. التخزين دائمًا بالكيلوغرام، والتحويل يحدث في العرض فقط،
 * حتى لا تختلط الوحدات في السجلات.
 */
enum class WeightUnit(val id: String, val labelAr: String) {
    KG("kg", "كغ"),
    LB("lb", "رطل"),
    ;

    companion object {
        fun fromId(id: String?): WeightUnit =
            entries.firstOrNull { it.id == id } ?: KG
    }

    fun fromKilograms(kg: Double): Double = when (this) {
        KG -> kg
        LB -> kg * KG_TO_LB
    }

    fun toKilograms(value: Double): Double = when (this) {
        KG -> value
        LB -> value / KG_TO_LB
    }

    /** تنسيق قصير: «42.5 كغ» أو «94 رطل». */
    fun format(kg: Double): String {
        val value = fromKilograms(kg)
        val df = DecimalFormat("0.#", DecimalFormatSymbols(Locale.US))
        return "${df.format(value)} $labelAr"
    }

    private companion object {
        const val KG_TO_LB = 2.2046226218
    }
}

/** تقريب لزيادة عملية في الحمل، مثل 2.5 كغ. */
fun roundedIncrement(kg: Double, step: Double = 2.5): Double =
    ((kg / step).roundToInt() * step)
