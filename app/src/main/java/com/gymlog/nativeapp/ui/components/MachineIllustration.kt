package com.gymlog.nativeapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.gymlog.nativeapp.ui.theme.Palette

/**
 * رسومات الآلات والأدوات مرسومة بالكامل داخل التطبيق بـ Canvas.
 * لا صور مستوردة، لا SVG خارجي، لا مكتبات وسائط — كل شيء أصول متجهية مكتوبة هنا.
 *
 * كل رسم مبني على إحداثيات نسبية (0..1) حتى يتحجّم بأي مقاس.
 * الغرض توضيحي للتعرف على الجهاز، وليس دليل تشغيل أو تصويرًا واقعيًا.
 */
enum class MachineArt {
    CHEST_PRESS,
    PEC_DECK,
    INCLINE_PRESS,
    SHOULDER_PRESS,
    LATERAL_RAISE,
    REVERSE_PEC_DECK,
    LAT_PULLDOWN,
    ASSISTED_PULLUP,
    SEATED_ROW,
    CHEST_SUPPORTED_ROW,
    CABLE_STATION,
    LEG_PRESS,
    HACK_SQUAT,
    LEG_EXTENSION,
    SEATED_LEG_CURL,
    LYING_LEG_CURL,
    HIP_THRUST,
    HIP_ABDUCTION,
    CALF_RAISE,
    BACK_EXTENSION,
    PREACHER_CURL,
    SMITH_MACHINE,
    POWER_RACK,
    BENCH,
    DUMBBELLS,
    PULLUP_BAR,
    AB_CRUNCH,
    TREADMILL,
    BIKE,
    FLOOR_MAT,
    ;

    companion object {
        fun forEquipment(equipmentId: String): MachineArt = when (equipmentId) {
            "chest_press_machine" -> CHEST_PRESS
            "pec_deck" -> PEC_DECK
            "incline_chest_press_machine" -> INCLINE_PRESS
            "shoulder_press_machine" -> SHOULDER_PRESS
            "lateral_raise_machine" -> LATERAL_RAISE
            "reverse_pec_deck" -> REVERSE_PEC_DECK
            "lat_pulldown" -> LAT_PULLDOWN
            "assisted_pullup" -> ASSISTED_PULLUP
            "seated_row_machine" -> SEATED_ROW
            "chest_supported_row" -> CHEST_SUPPORTED_ROW
            "cable_crossover" -> CABLE_STATION
            "leg_press" -> LEG_PRESS
            "hack_squat" -> HACK_SQUAT
            "leg_extension" -> LEG_EXTENSION
            "seated_leg_curl" -> SEATED_LEG_CURL
            "lying_leg_curl" -> LYING_LEG_CURL
            "hip_thrust_machine" -> HIP_THRUST
            "hip_abduction_machine" -> HIP_ABDUCTION
            "calf_raise_machine" -> CALF_RAISE
            "back_extension_bench" -> BACK_EXTENSION
            "preacher_curl_machine" -> PREACHER_CURL
            "smith_machine" -> SMITH_MACHINE
            "power_rack" -> POWER_RACK
            "flat_bench" -> BENCH
            "dumbbell_rack" -> DUMBBELLS
            "pullup_bar" -> PULLUP_BAR
            "ab_crunch_machine" -> AB_CRUNCH
            "treadmill" -> TREADMILL
            "stationary_bike" -> BIKE
            else -> FLOOR_MAT
        }
    }
}

/**
 * صورة/رسم الجهاز.
 *
 * @param art نوع الرسم.
 * @param compact نسخة أصغر (بطاقات القوائم) بنفس الشكل.
 */
@Composable
fun MachineIllustration(
    art: MachineArt,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Box(
        modifier = modifier
            .testTag("machine_art_${art.name.lowercase()}")
            .background(
                brush = Brush.verticalGradient(
                    listOf(Palette.SurfaceSoft, Color(0xFFEDE5D8)),
                ),
                shape = RoundedCornerShape(if (compact) 12.dp else 18.dp),
            ),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val s = minOf(size.width, size.height)
            val ox = (size.width - s) / 2f
            val oy = (size.height - s) / 2f
            val ctx = ArtContext(
                scope = this,
                ox = ox,
                oy = oy,
                s = s,
                frame = Palette.Ink.copy(alpha = 0.72f),
                frameSoft = Palette.Ink.copy(alpha = 0.30f),
                metal = Color(0xFFB9BFBF),
                pad = Color(0xFF6B6259),
                padSoft = Color(0xFF8C8278),
                accent = Palette.Accent,
                weight = Color(0xFF4A5560),
                highlight = Color.White.copy(alpha = 0.65f),
                compact = compact,
            )
            ctx.drawFloor()
            when (art) {
                MachineArt.CHEST_PRESS -> ctx.chestPress()
                MachineArt.PEC_DECK -> ctx.pecDeck()
                MachineArt.INCLINE_PRESS -> ctx.inclinePress()
                MachineArt.SHOULDER_PRESS -> ctx.shoulderPress()
                MachineArt.LATERAL_RAISE -> ctx.lateralRaise()
                MachineArt.REVERSE_PEC_DECK -> ctx.reversePecDeck()
                MachineArt.LAT_PULLDOWN -> ctx.latPulldown()
                MachineArt.ASSISTED_PULLUP -> ctx.assistedPullup()
                MachineArt.SEATED_ROW -> ctx.seatedRow()
                MachineArt.CHEST_SUPPORTED_ROW -> ctx.chestSupportedRow()
                MachineArt.CABLE_STATION -> ctx.cableStation()
                MachineArt.LEG_PRESS -> ctx.legPress()
                MachineArt.HACK_SQUAT -> ctx.hackSquat()
                MachineArt.LEG_EXTENSION -> ctx.legExtension()
                MachineArt.SEATED_LEG_CURL -> ctx.seatedLegCurl()
                MachineArt.LYING_LEG_CURL -> ctx.lyingLegCurl()
                MachineArt.HIP_THRUST -> ctx.hipThrust()
                MachineArt.HIP_ABDUCTION -> ctx.hipAbduction()
                MachineArt.CALF_RAISE -> ctx.calfRaise()
                MachineArt.BACK_EXTENSION -> ctx.backExtension()
                MachineArt.PREACHER_CURL -> ctx.preacherCurl()
                MachineArt.SMITH_MACHINE -> ctx.smithMachine()
                MachineArt.POWER_RACK -> ctx.powerRack()
                MachineArt.BENCH -> ctx.bench()
                MachineArt.DUMBBELLS -> ctx.dumbbells()
                MachineArt.PULLUP_BAR -> ctx.pullupBar()
                MachineArt.AB_CRUNCH -> ctx.abCrunch()
                MachineArt.TREADMILL -> ctx.treadmill()
                MachineArt.BIKE -> ctx.bike()
                MachineArt.FLOOR_MAT -> ctx.floorMat()
            }
        }
    }
}

/** أدوات رسم مختصرة بإحداثيات نسبية. */
private class ArtContext(
    val scope: DrawScope,
    val ox: Float,
    val oy: Float,
    val s: Float,
    val frame: Color,
    val frameSoft: Color,
    val metal: Color,
    val pad: Color,
    val padSoft: Color,
    val accent: Color,
    val weight: Color,
    val highlight: Color,
    val compact: Boolean,
) {
    private fun x(f: Float) = ox + f * s
    private fun y(f: Float) = oy + f * s
    private fun w(f: Float) = f * s

    fun bar(
        x1: Float, y1: Float, x2: Float, y2: Float,
        thickness: Float = 0.015f,
        color: Color = frame,
    ) = scope.drawLine(
        color = color,
        start = Offset(x(x1), y(y1)),
        end = Offset(x(x2), y(y2)),
        strokeWidth = w(thickness),
        cap = androidx.compose.ui.graphics.StrokeCap.Round,
    )

    fun rect(
        x1: Float, y1: Float, x2: Float, y2: Float,
        color: Color = frameSoft,
        radius: Float = 0.02f,
        stroke: Boolean = false,
    ) {
        val topLeft = Offset(x(x1), y(y1))
        val size = Size(w(x2 - x1), w(y2 - y1))
        val corner = CornerRadius(w(radius))
        if (stroke) {
            scope.drawRoundRect(
                color = color, topLeft = topLeft, size = size,
                cornerRadius = corner, style = Stroke(width = w(0.012f)),
            )
        } else {
            scope.drawRoundRect(color = color, topLeft = topLeft, size = size, cornerRadius = corner)
        }
    }

    fun oval(
        cx: Float, cy: Float, rx: Float, ry: Float,
        color: Color,
        stroke: Boolean = false,
    ) {
        val topLeft = Offset(x(cx - rx), y(cy - ry))
        val size = Size(w(rx * 2), w(ry * 2))
        if (stroke) {
            scope.drawOval(color = color, topLeft = topLeft, size = size, style = Stroke(width = w(0.012f)))
        } else {
            scope.drawOval(color = color, topLeft = topLeft, size = size)
        }
    }

    fun circle(cx: Float, cy: Float, r: Float, color: Color, stroke: Boolean = false) =
        oval(cx, cy, r, r, color, stroke)

    fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Color, thickness: Float = 0.008f) =
        bar(x1, y1, x2, y2, thickness, color)

    fun path(points: List<Pair<Float, Float>>, color: Color, closed: Boolean = false, strokeWidth: Float = 0.014f) {
        val p = Path()
        points.forEachIndexed { index, (px, py) ->
            if (index == 0) p.moveTo(x(px), y(py)) else p.lineTo(x(px), y(py))
        }
        if (closed) p.close()
        scope.drawPath(p, color, style = Stroke(width = w(strokeWidth), cap = androidx.compose.ui.graphics.StrokeCap.Round))
    }

    fun filledPath(points: List<Pair<Float, Float>>, color: Color) {
        val p = Path()
        points.forEachIndexed { index, (px, py) ->
            if (index == 0) p.moveTo(x(px), y(py)) else p.lineTo(x(px), y(py))
        }
        p.close()
        scope.drawPath(p, color)
    }

    /** قاعدة أرضية وظل خفيف يثبت الرسم. */
    fun drawFloor() {
        scope.drawRect(
            color = frameSoft.copy(alpha = 0.35f),
            topLeft = Offset(x(0.06f), y(0.925f)),
            size = Size(w(0.88f), w(0.006f)),
        )
        scope.drawOval(
            color = frameSoft.copy(alpha = 0.18f),
            topLeft = Offset(x(0.18f), y(0.885f)),
            size = Size(w(0.64f), w(0.05f)),
        )
    }

    /** عمود مع مكدّس أوزان. */
    fun weightStack(left: Float, top: Float, bottom: Float) {
        rect(left, top, left + 0.075f, bottom, frameSoft, 0.012f)
        var yy = top + 0.035f
        while (yy < bottom - 0.02f) {
            rect(left + 0.008f, yy, left + 0.067f, yy + 0.028f, metal, 0.008f)
            yy += 0.038f
        }
        line(left + 0.037f, top - 0.02f, left + 0.037f, top, accent, 0.01f)
    }
}

// ============ الرسومات ============

private fun ArtContext.chestPress() {
    rect(0.20f, 0.78f, 0.80f, 0.86f, frame, 0.02f)          // قاعدة
    rect(0.30f, 0.52f, 0.62f, 0.58f, pad, 0.03f)             // مقعد
    rect(0.30f, 0.30f, 0.40f, 0.52f, pad, 0.04f)             // مسند الظهر
    bar(0.62f, 0.56f, 0.62f, 0.40f)                          // ذراع
    bar(0.62f, 0.40f, 0.52f, 0.34f)
    rect(0.44f, 0.30f, 0.54f, 0.355f, padSoft, 0.02f)        // المقابض
    line(0.42f, 0.33f, 0.56f, 0.33f, accent, 0.012f)
    weightStack(0.72f, 0.42f, 0.80f)
    bar(0.70f, 0.44f, 0.62f, 0.44f)
    bar(0.38f, 0.58f, 0.38f, 0.78f)
}

private fun ArtContext.pecDeck() {
    rect(0.22f, 0.80f, 0.78f, 0.87f, frame, 0.02f)
    rect(0.40f, 0.55f, 0.60f, 0.61f, pad, 0.03f)
    rect(0.42f, 0.32f, 0.58f, 0.55f, pad, 0.05f)             // مسند الظهر
    bar(0.34f, 0.46f, 0.44f, 0.40f)                          // ذراعا التفتيح
    bar(0.66f, 0.46f, 0.56f, 0.40f)
    rect(0.28f, 0.43f, 0.36f, 0.50f, padSoft, 0.02f)
    rect(0.64f, 0.43f, 0.72f, 0.50f, padSoft, 0.02f)
    weightStack(0.73f, 0.52f, 0.79f)
    circle(0.50f, 0.20f, 0.035f, accent)
    bar(0.50f, 0.235f, 0.50f, 0.32f)
}

private fun ArtContext.inclinePress() {
    rect(0.20f, 0.80f, 0.80f, 0.87f, frame, 0.02f)
    bar(0.36f, 0.72f, 0.52f, 0.34f, 0.07f, pad)               // مقعد مائل
    rect(0.28f, 0.72f, 0.36f, 0.78f, pad, 0.02f)
    bar(0.54f, 0.34f, 0.62f, 0.55f)                           // أذرع
    bar(0.44f, 0.30f, 0.56f, 0.30f, 0.02f, accent)
    circle(0.44f, 0.30f, 0.028f, weight)
    circle(0.56f, 0.30f, 0.028f, weight)
    weightStack(0.70f, 0.46f, 0.78f)
    bar(0.68f, 0.50f, 0.62f, 0.50f)
}

private fun ArtContext.shoulderPress() {
    rect(0.22f, 0.80f, 0.78f, 0.87f, frame, 0.02f)
    rect(0.34f, 0.56f, 0.58f, 0.62f, pad, 0.03f)
    rect(0.36f, 0.34f, 0.46f, 0.56f, pad, 0.04f)              // ظهر
    bar(0.56f, 0.60f, 0.56f, 0.38f)
    bar(0.44f, 0.36f, 0.60f, 0.28f)                           // مسار الضغط
    rect(0.56f, 0.24f, 0.66f, 0.30f, padSoft, 0.02f)
    weightStack(0.70f, 0.48f, 0.78f)
    bar(0.68f, 0.52f, 0.60f, 0.52f)
}

private fun ArtContext.lateralRaise() {
    rect(0.22f, 0.80f, 0.78f, 0.87f, frame, 0.02f)
    rect(0.42f, 0.56f, 0.58f, 0.62f, pad, 0.03f)
    rect(0.44f, 0.36f, 0.56f, 0.56f, pad, 0.05f)
    bar(0.44f, 0.44f, 0.30f, 0.36f)                           // رفرفة جانبية
    bar(0.56f, 0.44f, 0.70f, 0.36f)
    circle(0.29f, 0.355f, 0.026f, accent)
    circle(0.71f, 0.355f, 0.026f, accent)
    weightStack(0.72f, 0.54f, 0.80f)
}

private fun ArtContext.reversePecDeck() {
    rect(0.22f, 0.80f, 0.78f, 0.87f, frame, 0.02f)
    rect(0.42f, 0.57f, 0.58f, 0.63f, pad, 0.03f)
    rect(0.40f, 0.36f, 0.52f, 0.57f, pad, 0.05f)              // مسند صدر
    bar(0.40f, 0.44f, 0.28f, 0.44f)                           // ذراعان للخلف
    bar(0.52f, 0.44f, 0.64f, 0.44f)
    rect(0.24f, 0.41f, 0.31f, 0.47f, padSoft, 0.02f)
    weightStack(0.68f, 0.52f, 0.76f)
}

private fun ArtContext.latPulldown() {
    rect(0.22f, 0.80f, 0.78f, 0.87f, frame, 0.02f)
    bar(0.32f, 0.82f, 0.32f, 0.24f, 0.018f)                   // عمودان
    bar(0.66f, 0.82f, 0.66f, 0.24f, 0.018f)
    bar(0.30f, 0.24f, 0.68f, 0.24f, 0.02f)                    // عارضة
    bar(0.40f, 0.24f, 0.40f, 0.36f, 0.010f, metal)            // كابل
    bar(0.32f, 0.36f, 0.52f, 0.36f, 0.016f, accent)           // بار السحب
    rect(0.36f, 0.60f, 0.52f, 0.66f, pad, 0.03f)              // مقعد
    rect(0.38f, 0.40f, 0.46f, 0.60f, pad, 0.04f)
    rect(0.34f, 0.66f, 0.40f, 0.70f, padSoft, 0.02f)          // وسادة الفخذ
    weightStack(0.70f, 0.42f, 0.80f)
}

private fun ArtContext.assistedPullup() {
    rect(0.20f, 0.80f, 0.80f, 0.87f, frame, 0.02f)
    bar(0.26f, 0.82f, 0.26f, 0.20f, 0.018f)
    bar(0.64f, 0.82f, 0.64f, 0.20f, 0.018f)
    bar(0.24f, 0.20f, 0.66f, 0.20f, 0.02f)
    bar(0.30f, 0.20f, 0.34f, 0.26f, 0.014f, accent)           // مقابض
    bar(0.60f, 0.20f, 0.56f, 0.26f, 0.014f, accent)
    rect(0.36f, 0.60f, 0.50f, 0.66f, pad, 0.03f)              // منصة المساعدة
    rect(0.36f, 0.66f, 0.50f, 0.72f, padSoft, 0.02f)
    weightStack(0.70f, 0.46f, 0.80f)
}

private fun ArtContext.seatedRow() {
    rect(0.18f, 0.80f, 0.82f, 0.87f, frame, 0.02f)
    rect(0.30f, 0.58f, 0.50f, 0.64f, pad, 0.03f)              // مقعد
    rect(0.28f, 0.38f, 0.36f, 0.58f, pad, 0.04f)              // ظهر
    rect(0.24f, 0.68f, 0.36f, 0.76f, padSoft, 0.02f)          // مسند قدم
    bar(0.38f, 0.47f, 0.58f, 0.50f, 0.014f, accent)           // كابل
    rect(0.56f, 0.46f, 0.62f, 0.54f, weight, 0.02f)           // مقبض
    circle(0.66f, 0.52f, 0.05f, metal, stroke = true)         // بكرة
    bar(0.62f, 0.52f, 0.66f, 0.52f, 0.010f, metal)
    weightStack(0.72f, 0.44f, 0.82f)
}

private fun ArtContext.chestSupportedRow() {
    rect(0.20f, 0.80f, 0.80f, 0.87f, frame, 0.02f)
    rect(0.34f, 0.44f, 0.50f, 0.52f, pad, 0.03f)              // مسند صدر
    rect(0.34f, 0.52f, 0.48f, 0.60f, padSoft, 0.02f)
    bar(0.34f, 0.60f, 0.34f, 0.80f)
    bar(0.34f, 0.48f, 0.24f, 0.42f, 0.012f, accent)           // أذرع السحب
    bar(0.34f, 0.48f, 0.24f, 0.54f, 0.012f, accent)
    circle(0.22f, 0.42f, 0.022f, weight)
    circle(0.22f, 0.54f, 0.022f, weight)
    weightStack(0.64f, 0.44f, 0.76f)
}

private fun ArtContext.cableStation() {
    rect(0.18f, 0.80f, 0.82f, 0.87f, frame, 0.02f)
    bar(0.24f, 0.82f, 0.24f, 0.18f, 0.016f)
    bar(0.76f, 0.82f, 0.76f, 0.18f, 0.016f)
    bar(0.24f, 0.18f, 0.76f, 0.18f, 0.016f)
    weightStack(0.20f, 0.44f, 0.60f)
    weightStack(0.71f, 0.44f, 0.60f)
    circle(0.27f, 0.28f, 0.03f, metal, stroke = true)
    circle(0.73f, 0.28f, 0.03f, metal, stroke = true)
    circle(0.30f, 0.28f, 0.022f, metal, stroke = true)
    bar(0.30f, 0.30f, 0.44f, 0.46f, 0.010f, accent)
    bar(0.70f, 0.30f, 0.56f, 0.46f, 0.010f, accent)
    circle(0.44f, 0.47f, 0.018f, weight)
    circle(0.56f, 0.47f, 0.018f, weight)
}

private fun ArtContext.legPress() {
    rect(0.16f, 0.82f, 0.84f, 0.88f, frame, 0.02f)
    bar(0.22f, 0.80f, 0.36f, 0.50f, 0.018f)                   // هيكل مائل
    rect(0.30f, 0.46f, 0.46f, 0.54f, pad, 0.03f)              // مقعد
    rect(0.28f, 0.52f, 0.34f, 0.60f, padSoft, 0.02f)
    filledPath(
        listOf(0.52f to 0.22f, 0.78f to 0.44f, 0.74f to 0.50f, 0.48f to 0.30f),
        pad,
    )                                                          // منصة القدم
    circle(0.60f, 0.40f, 0.06f, weight)
    circle(0.70f, 0.28f, 0.05f, weight)
    rect(0.24f, 0.66f, 0.34f, 0.74f, frameSoft, 0.02f)
}

private fun ArtContext.hackSquat() {
    rect(0.18f, 0.82f, 0.82f, 0.88f, frame, 0.02f)
    bar(0.26f, 0.82f, 0.34f, 0.24f, 0.020f)
    bar(0.62f, 0.82f, 0.54f, 0.24f, 0.020f)
    bar(0.34f, 0.24f, 0.54f, 0.24f, 0.016f)
    rect(0.36f, 0.30f, 0.52f, 0.36f, pad, 0.03f)              // مسند الكتف
    rect(0.36f, 0.36f, 0.50f, 0.58f, padSoft, 0.03f)
    filledPath(
        listOf(0.34f to 0.72f, 0.54f to 0.66f, 0.58f to 0.72f, 0.38f to 0.78f),
        pad,
    )                                                          // منصة القدمين
    circle(0.30f, 0.34f, 0.05f, weight)
    circle(0.72f, 0.60f, 0.05f, weight)
}

private fun ArtContext.legExtension() {
    rect(0.20f, 0.80f, 0.80f, 0.87f, frame, 0.02f)
    rect(0.34f, 0.54f, 0.56f, 0.60f, pad, 0.03f)
    rect(0.34f, 0.36f, 0.42f, 0.54f, pad, 0.04f)
    bar(0.56f, 0.58f, 0.62f, 0.66f, 0.018f)                   // ذراع
    rect(0.60f, 0.62f, 0.72f, 0.68f, padSoft, 0.02f)          // وسادة الساق
    circle(0.62f, 0.66f, 0.03f, metal, stroke = true)          // محور الركبة
    weightStack(0.72f, 0.50f, 0.80f)
    bar(0.70f, 0.64f, 0.74f, 0.64f, 0.010f, frameSoft)
}

private fun ArtContext.seatedLegCurl() {
    rect(0.20f, 0.80f, 0.80f, 0.87f, frame, 0.02f)
    rect(0.32f, 0.56f, 0.54f, 0.62f, pad, 0.03f)
    rect(0.32f, 0.36f, 0.40f, 0.56f, pad, 0.04f)
    bar(0.54f, 0.60f, 0.62f, 0.70f, 0.018f)
    rect(0.60f, 0.56f, 0.70f, 0.62f, padSoft, 0.02f)
    bar(0.58f, 0.70f, 0.54f, 0.64f, 0.012f, metal)             // كابل الثني
    weightStack(0.72f, 0.44f, 0.80f)
    circle(0.62f, 0.62f, 0.026f, metal, stroke = true)
}

private fun ArtContext.lyingLegCurl() {
    rect(0.16f, 0.80f, 0.84f, 0.87f, frame, 0.02f)
    rect(0.24f, 0.60f, 0.68f, 0.66f, pad, 0.04f)              // مسند مستلقٍ
    rect(0.24f, 0.54f, 0.32f, 0.60f, padSoft, 0.02f)          // وسادة الصدر
    bar(0.66f, 0.62f, 0.74f, 0.54f, 0.016f)
    rect(0.70f, 0.48f, 0.80f, 0.54f, padSoft, 0.02f)          // وسادة السمانة
    weightStack(0.78f, 0.60f, 0.84f)
    circle(0.74f, 0.56f, 0.024f, metal, stroke = true)
}

private fun ArtContext.hipThrust() {
    rect(0.16f, 0.82f, 0.84f, 0.88f, frame, 0.02f)
    rect(0.30f, 0.58f, 0.50f, 0.66f, pad, 0.03f)              // مسند الظهر
    bar(0.42f, 0.44f, 0.62f, 0.44f, 0.020f, weight)            // بار
    circle(0.42f, 0.44f, 0.05f, weight)
    circle(0.62f, 0.44f, 0.05f, weight)
    bar(0.50f, 0.48f, 0.56f, 0.66f, 0.026f, pad)               // حوض مرفوع
    bar(0.56f, 0.68f, 0.72f, 0.76f, 0.026f, pad)
    rect(0.58f, 0.74f, 0.72f, 0.80f, padSoft, 0.02f)           // مسند القدمين
    rect(0.22f, 0.70f, 0.34f, 0.78f, frameSoft, 0.02f)
}

private fun ArtContext.hipAbduction() {
    rect(0.20f, 0.80f, 0.80f, 0.87f, frame, 0.02f)
    rect(0.40f, 0.58f, 0.58f, 0.64f, pad, 0.03f)
    rect(0.40f, 0.38f, 0.48f, 0.58f, pad, 0.04f)
    bar(0.44f, 0.62f, 0.26f, 0.58f, 0.026f, padSoft)           // ساق مبعّدة
    bar(0.54f, 0.62f, 0.72f, 0.58f, 0.026f, padSoft)
    circle(0.25f, 0.58f, 0.028f, accent)
    circle(0.73f, 0.58f, 0.028f, accent)
    weightStack(0.70f, 0.44f, 0.78f)
}

private fun ArtContext.calfRaise() {
    rect(0.20f, 0.80f, 0.80f, 0.87f, frame, 0.02f)
    rect(0.32f, 0.20f, 0.46f, 0.26f, pad, 0.03f)              // وسادة الكتف
    rect(0.36f, 0.26f, 0.42f, 0.54f, padSoft, 0.02f)
    rect(0.34f, 0.54f, 0.44f, 0.60f, pad, 0.02f)
    rect(0.30f, 0.76f, 0.48f, 0.80f, frameSoft, 0.01f)         // منصة القدم
    bar(0.50f, 0.24f, 0.62f, 0.24f, 0.018f)
    weightStack(0.62f, 0.40f, 0.80f)
    circle(0.44f, 0.70f, 0.014f, accent)                       // الكاحل
}

private fun ArtContext.backExtension() {
    rect(0.18f, 0.80f, 0.82f, 0.87f, frame, 0.02f)
    bar(0.30f, 0.82f, 0.42f, 0.34f, 0.020f)                   // مسند مائل
    bar(0.66f, 0.82f, 0.54f, 0.52f, 0.020f)
    rect(0.38f, 0.40f, 0.56f, 0.48f, pad, 0.03f)              // وسادة الورك
    rect(0.58f, 0.32f, 0.66f, 0.38f, padSoft, 0.02f)
    bar(0.30f, 0.70f, 0.44f, 0.64f, 0.018f)                    // مسند القدم
}

private fun ArtContext.preacherCurl() {
    rect(0.20f, 0.80f, 0.80f, 0.87f, frame, 0.02f)
    rect(0.32f, 0.58f, 0.52f, 0.64f, pad, 0.03f)
    rect(0.32f, 0.40f, 0.40f, 0.58f, pad, 0.04f)
    filledPath(
        listOf(0.40f to 0.40f, 0.60f to 0.32f, 0.62f to 0.40f, 0.42f to 0.48f),
        padSoft,
    )                                                          // وسادة مائلة
    bar(0.62f, 0.44f, 0.70f, 0.34f, 0.016f, weight)            // بار
    circle(0.70f, 0.34f, 0.032f, weight)
    weightStack(0.72f, 0.52f, 0.80f)
}

private fun ArtContext.smithMachine() {
    rect(0.16f, 0.82f, 0.84f, 0.88f, frame, 0.02f)
    bar(0.26f, 0.84f, 0.26f, 0.16f, 0.018f)
    bar(0.74f, 0.84f, 0.74f, 0.16f, 0.018f)
    bar(0.26f, 0.16f, 0.74f, 0.16f, 0.020f)
    bar(0.30f, 0.44f, 0.70f, 0.44f, 0.022f, weight)            // البار
    circle(0.30f, 0.44f, 0.05f, weight)
    circle(0.70f, 0.44f, 0.05f, weight)
    bar(0.28f, 0.60f, 0.28f, 0.66f, 0.010f, accent)            // خطافات الأمان
    bar(0.72f, 0.60f, 0.72f, 0.66f, 0.010f, accent)
    rect(0.38f, 0.60f, 0.62f, 0.66f, pad, 0.03f)
}

private fun ArtContext.powerRack() {
    rect(0.14f, 0.82f, 0.86f, 0.88f, frame, 0.02f)
    bar(0.22f, 0.84f, 0.22f, 0.14f, 0.020f)
    bar(0.78f, 0.84f, 0.78f, 0.14f, 0.020f)
    bar(0.22f, 0.14f, 0.78f, 0.14f, 0.020f)
    bar(0.30f, 0.50f, 0.70f, 0.50f, 0.022f, weight)            // البار على الشماعات
    circle(0.30f, 0.50f, 0.05f, weight)
    circle(0.70f, 0.50f, 0.05f, weight)
    bar(0.24f, 0.68f, 0.76f, 0.68f, 0.014f, accent)            // أذرع أمان
    rect(0.36f, 0.66f, 0.64f, 0.70f, padSoft, 0.02f)
}

private fun ArtContext.bench() {
    rect(0.16f, 0.80f, 0.84f, 0.87f, frame, 0.02f)
    rect(0.24f, 0.56f, 0.70f, 0.64f, pad, 0.04f)              // المقعد
    bar(0.28f, 0.64f, 0.28f, 0.80f, 0.018f)
    bar(0.66f, 0.64f, 0.66f, 0.80f, 0.018f)
    bar(0.30f, 0.42f, 0.62f, 0.42f, 0.016f, weight)            // بار أعلى المقعد
    circle(0.30f, 0.42f, 0.045f, weight)
    circle(0.62f, 0.42f, 0.045f, weight)
}

private fun ArtContext.dumbbells() {
    rect(0.16f, 0.80f, 0.84f, 0.87f, frame, 0.02f)
    rect(0.20f, 0.66f, 0.80f, 0.72f, frameSoft, 0.02f)         // رف
    bar(0.20f, 0.74f, 0.20f, 0.80f, 0.014f)
    bar(0.80f, 0.74f, 0.80f, 0.80f, 0.014f)
    // ثلاثة أزواج دمبل بأحجام متدرجة
    val pairs = listOf(Triple(0.28f, 0.62f, 0.030f), Triple(0.50f, 0.58f, 0.040f), Triple(0.72f, 0.54f, 0.050f))
    pairs.forEach { (cx, cy, r) ->
        bar(cx - 0.07f, cy, cx + 0.07f, cy, 0.016f, frame)
        rect(cx - 0.09f, cy - r, cx - 0.055f, cy + r, weight, 0.012f)
        rect(cx + 0.055f, cy - r, cx + 0.09f, cy + r, weight, 0.012f)
    }
}

private fun ArtContext.pullupBar() {
    rect(0.16f, 0.82f, 0.84f, 0.88f, frame, 0.02f)
    bar(0.26f, 0.82f, 0.26f, 0.18f, 0.018f)
    bar(0.74f, 0.82f, 0.74f, 0.18f, 0.018f)
    bar(0.22f, 0.18f, 0.78f, 0.18f, 0.020f, weight)
    circle(0.32f, 0.18f, 0.022f, accent)                       // قبضات
    circle(0.68f, 0.18f, 0.022f, accent)
    bar(0.22f, 0.82f, 0.78f, 0.82f, 0.014f, frameSoft)
}

private fun ArtContext.abCrunch() {
    rect(0.20f, 0.80f, 0.80f, 0.87f, frame, 0.02f)
    rect(0.32f, 0.58f, 0.56f, 0.64f, pad, 0.03f)
    rect(0.30f, 0.40f, 0.38f, 0.58f, pad, 0.04f)
    bar(0.38f, 0.40f, 0.56f, 0.34f, 0.024f, padSoft)           // مسند الصدر
    bar(0.56f, 0.36f, 0.62f, 0.52f, 0.012f, metal)
    circle(0.62f, 0.34f, 0.03f, metal, stroke = true)
    weightStack(0.70f, 0.46f, 0.80f)
}

private fun ArtContext.treadmill() {
    filledPath(
        listOf(0.22f to 0.84f, 0.72f to 0.84f, 0.66f to 0.72f, 0.28f to 0.72f),
        frameSoft,
    )                                                          // السير
    rect(0.26f, 0.72f, 0.68f, 0.76f, pad, 0.02f)
    bar(0.26f, 0.76f, 0.26f, 0.86f, 0.014f, frame)
    bar(0.68f, 0.76f, 0.68f, 0.86f, 0.014f, frame)
    bar(0.66f, 0.74f, 0.74f, 0.34f, 0.016f, frame)             // عمود
    bar(0.74f, 0.34f, 0.60f, 0.28f, 0.020f, frame)             // المقابض
    rect(0.66f, 0.30f, 0.76f, 0.42f, Color(0xFF3A4249), 0.02f) // الشاشة
    rect(0.68f, 0.32f, 0.74f, 0.36f, accent, 0.01f)
}

private fun ArtContext.bike() {
    rect(0.18f, 0.82f, 0.82f, 0.88f, frame, 0.02f)
    circle(0.66f, 0.68f, 0.12f, frame, stroke = true)          // دولاب
    circle(0.66f, 0.68f, 0.035f, metal)
    bar(0.66f, 0.68f, 0.44f, 0.56f, 0.018f)
    bar(0.44f, 0.56f, 0.40f, 0.40f, 0.018f)                    // عمود المقود
    bar(0.34f, 0.34f, 0.48f, 0.34f, 0.016f, frame)             // المقود
    rect(0.36f, 0.56f, 0.50f, 0.60f, pad, 0.02f)               // المقعد
    bar(0.40f, 0.40f, 0.40f, 0.34f, 0.014f)
    bar(0.44f, 0.58f, 0.56f, 0.74f, 0.018f)
    bar(0.58f, 0.74f, 0.60f, 0.68f, 0.014f, frame)
}

private fun ArtContext.floorMat() {
    rect(0.20f, 0.62f, 0.80f, 0.78f, paletteMatSoft(), 0.06f)
    rect(0.24f, 0.66f, 0.76f, 0.74f, Color.White.copy(alpha = 0.35f), 0.03f)
    bar(0.22f, 0.80f, 0.78f, 0.80f, 0.008f, frameSoft)
}

private fun paletteMatSoft() = Color(0xFFDCC8AE)
