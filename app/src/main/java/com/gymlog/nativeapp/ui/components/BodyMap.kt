package com.gymlog.nativeapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.gymlog.nativeapp.domain.MuscleGroup
import com.gymlog.nativeapp.ui.theme.PrimaryMuscleColor
import com.gymlog.nativeapp.ui.theme.Palette
import com.gymlog.nativeapp.ui.theme.SelectableMuscleColor
import kotlin.math.min

/**
 * خريطة الجسم: رسم توضيحي أمامي/خلفي داخل Compose Canvas.
 *
 * تنبيه تصميمي مقصود ومذكور في المرجع: الخريطة «توضيحية للتصفح»
 * وليست تشريحًا دقيقًا ولا أداة قياس.
 *
 * المناطق قابلة للنقر، وتُمثّل مجموعات عضلية عملية (وليست عضلات فردية).
 */
private data class MuscleZone(
    val muscle: MuscleGroup,
    val front: List<Region> = emptyList(),
    val back: List<Region> = emptyList(),
)

/** شكل تقريبي: مستطيل مستدير أو بيضاوي، بإحداثيات نسبية 0..1. */
private sealed interface Region {
    data class Ellipse(
        val cx: Float,
        val cy: Float,
        val rx: Float,
        val ry: Float,
    ) : Region

    data class Rounded(
        val x: Float,
        val y: Float,
        val w: Float,
        val h: Float,
        val corner: Float = 0.35f,
    ) : Region
}

private val muscleZones: List<MuscleZone> = listOf(
    MuscleZone(
        muscle = MuscleGroup.SHOULDERS,
        front = listOf(Region.Ellipse(0.30f, 0.235f, 0.075f, 0.055f), Region.Ellipse(0.70f, 0.235f, 0.075f, 0.055f)),
        back = listOf(Region.Ellipse(0.30f, 0.235f, 0.075f, 0.055f), Region.Ellipse(0.70f, 0.235f, 0.075f, 0.055f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.CHEST,
        front = listOf(Region.Rounded(0.37f, 0.245f, 0.12f, 0.085f), Region.Rounded(0.51f, 0.245f, 0.12f, 0.085f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.BICEPS,
        front = listOf(Region.Rounded(0.27f, 0.31f, 0.075f, 0.115f), Region.Rounded(0.655f, 0.31f, 0.075f, 0.115f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.TRICEPS,
        back = listOf(Region.Rounded(0.27f, 0.31f, 0.075f, 0.115f), Region.Rounded(0.655f, 0.31f, 0.075f, 0.115f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.FOREARMS,
        front = listOf(Region.Rounded(0.25f, 0.44f, 0.065f, 0.095f), Region.Rounded(0.685f, 0.44f, 0.065f, 0.095f)),
        back = listOf(Region.Rounded(0.25f, 0.44f, 0.065f, 0.095f), Region.Rounded(0.685f, 0.44f, 0.065f, 0.095f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.ABS,
        front = listOf(Region.Rounded(0.425f, 0.345f, 0.15f, 0.135f, corner = 0.2f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.LOWER_BACK,
        back = listOf(Region.Rounded(0.425f, 0.335f, 0.15f, 0.10f, corner = 0.2f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.LATS,
        back = listOf(Region.Rounded(0.385f, 0.245f, 0.105f, 0.13f), Region.Rounded(0.51f, 0.245f, 0.105f, 0.13f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.BACK,
        back = listOf(Region.Rounded(0.46f, 0.22f, 0.08f, 0.075f, corner = 0.25f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.TRAPS,
        back = listOf(Region.Rounded(0.435f, 0.185f, 0.13f, 0.045f, corner = 0.6f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.GLUTES,
        back = listOf(Region.Rounded(0.40f, 0.485f, 0.09f, 0.075f), Region.Rounded(0.51f, 0.485f, 0.09f, 0.075f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.QUADS,
        front = listOf(Region.Rounded(0.395f, 0.545f, 0.10f, 0.165f), Region.Rounded(0.505f, 0.545f, 0.10f, 0.165f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.HAMSTRINGS,
        back = listOf(Region.Rounded(0.395f, 0.56f, 0.10f, 0.15f), Region.Rounded(0.505f, 0.56f, 0.10f, 0.15f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.ADDUCTORS,
        front = listOf(Region.Rounded(0.455f, 0.545f, 0.09f, 0.105f, corner = 0.3f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.CALVES,
        front = listOf(Region.Rounded(0.40f, 0.76f, 0.08f, 0.11f), Region.Rounded(0.52f, 0.76f, 0.08f, 0.11f)),
        back = listOf(Region.Rounded(0.40f, 0.76f, 0.08f, 0.11f), Region.Rounded(0.52f, 0.76f, 0.08f, 0.11f)),
    ),
    MuscleZone(
        muscle = MuscleGroup.CARDIO,
        front = listOf(Region.Ellipse(0.5f, 0.42f, 0.035f, 0.045f)),
    ),
)

private fun muscleZonesFor(showFront: Boolean): List<MuscleZone> =
    muscleZones.filter { zone -> if (showFront) zone.front.isNotEmpty() else zone.back.isNotEmpty() }

/**
 * @param selected العضلة المختارة حاليًا.
 * @param highlightedPrimary العضلات التي يُظهرها التمرين الحالي كاستهداف مباشر (اختياري).
 * @param highlightedSecondary العضلات المساعدة.
 */
@Composable
fun BodyMap(
    selected: MuscleGroup?,
    onMuscleSelected: (MuscleGroup) -> Unit,
    modifier: Modifier = Modifier,
    highlightedPrimary: List<MuscleGroup> = emptyList(),
    highlightedSecondary: List<MuscleGroup> = emptyList(),
) {
    var showFront by remember { mutableStateOf(true) }

    val interactive: Set<MuscleGroup> = remember(showFront) {
        muscleZonesFor(showFront).map { it.muscle }.toSet()
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    RoundedCornerShape(24.dp),
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf("أمامي" to true, "خلفي" to false).forEach { (label, isFront) ->
                val active = showFront == isFront
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                            RoundedCornerShape(20.dp),
                        )
                        .clickable { showFront = isFront }
                        .padding(vertical = 10.dp)
                        .testTag(if (isFront) "body_front_tab" else "body_back_tab"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .padding(top = 8.dp)
                .testTag("body_map_canvas")
                .pointerInput(showFront) {
                    detectTapGestures { offset ->
                        val side = min(size.width, size.height).toFloat()
                        val originX = (size.width - side) / 2f
                        val originY = (size.height - side) / 2f
                        val nx = (offset.x - originX) / side
                        val ny = (offset.y - originY) / side
                        if (nx !in 0f..1f || ny !in 0f..1f) return@detectTapGestures
                        hitTest(nx, ny, showFront)?.let(onMuscleSelected)
                    }
                },
        ) {
            val side = min(size.width, size.height)
            val originX = (size.width - side) / 2f
            val originY = (size.height - side) / 2f
            val colors = DrawColors(
                outline = Palette.Ink.copy(alpha = 0.10f),
                body = Color(0xFFF0E9DD),
                idle = SelectableMuscleColor,
                selected = PrimaryMuscleColor,
                primary = PrimaryMuscleColor,
                secondary = Color(0xFF8FBBA3),
                silhouette = Color(0xFFEAE1D3),
            )

            drawSilhouette(originX, originY, side, colors)

            muscleZonesFor(showFront).forEach { zone ->
                val color = when {
                    highlightedPrimary.contains(zone.muscle) -> colors.primary
                    highlightedSecondary.contains(zone.muscle) -> colors.secondary
                    selected == zone.muscle -> colors.selected
                    else -> colors.idle
                }
                val regions = if (showFront) zone.front else zone.back
                regions.forEach { region ->
                    drawRegion(region, originX, originY, side, color)
                }
            }
        }

        val legend = listOf(
            PrimaryMuscleColor to "استهداف مباشر",
            Color(0xFF8FBBA3) to "عضلة مساعدة",
            SelectableMuscleColor to "قابلة للاختيار",
        )
        legend.forEach { (color, label) ->
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(color, CircleShape),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 6.dp),
                )
            }
        }
        Text(
            text = "رسم توضيحي للتصفح فقط، وليس قياسًا طبيًا أو تشريحًا دقيقًا.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

private class DrawColors(
    val outline: Color,
    val body: Color,
    val idle: Color,
    val selected: Color,
    val primary: Color,
    val secondary: Color,
    val silhouette: Color,
)

/** هيكل مبسّط للجسم (رأس، جذع، ذراعان، رجلان) خلف مناطق العضلات. */
private fun DrawScope.drawSilhouette(originX: Float, originY: Float, side: Float, colors: DrawColors) {
    val paint = colors.silhouette
    fun x(f: Float) = originX + f * side
    fun y(f: Float) = originY + f * side
    fun w(f: Float) = f * side

    // الرقبة
    drawRoundRect(
        color = paint,
        topLeft = Offset(x(0.47f), y(0.17f)),
        size = Size(w(0.06f), w(0.05f)),
        cornerRadius = CornerRadius(w(0.02f)),
    )
    // الجذع
    drawRoundRect(
        color = paint,
        topLeft = Offset(x(0.36f), y(0.21f)),
        size = Size(w(0.28f), w(0.36f)),
        cornerRadius = CornerRadius(w(0.09f)),
    )
    // الحوض
    drawRoundRect(
        color = paint,
        topLeft = Offset(x(0.39f), y(0.46f)),
        size = Size(w(0.22f), w(0.09f)),
        cornerRadius = CornerRadius(w(0.04f)),
    )
    // الرأس
    drawOval(
        color = paint,
        topLeft = Offset(x(0.435f), y(0.045f)),
        size = Size(w(0.13f), w(0.15f)),
    )
    // الذراعان
    drawRoundRect(
        color = paint,
        topLeft = Offset(x(0.245f), y(0.24f)),
        size = Size(w(0.10f), w(0.30f)),
        cornerRadius = CornerRadius(w(0.05f)),
    )
    drawRoundRect(
        color = paint,
        topLeft = Offset(x(0.655f), y(0.24f)),
        size = Size(w(0.10f), w(0.30f)),
        cornerRadius = CornerRadius(w(0.05f)),
    )
    // الساقان
    drawRoundRect(
        color = paint,
        topLeft = Offset(x(0.375f), y(0.53f)),
        size = Size(w(0.12f), w(0.38f)),
        cornerRadius = CornerRadius(w(0.05f)),
    )
    drawRoundRect(
        color = paint,
        topLeft = Offset(x(0.505f), y(0.53f)),
        size = Size(w(0.12f), w(0.38f)),
        cornerRadius = CornerRadius(w(0.05f)),
    )
    // منتصف الجسم (خط)
    drawLine(
        color = colors.outline.copy(alpha = 0.25f),
        start = Offset(x(0.5f), y(0.22f)),
        end = Offset(x(0.5f), y(0.53f)),
        strokeWidth = w(0.004f),
    )
}

private fun DrawScope.drawRegion(
    region: Region,
    originX: Float,
    originY: Float,
    side: Float,
    color: Color,
) {
    val stroke = Stroke(width = side * 0.006f)
    val outlineColor = Color(0x33000000)
    when (region) {
        is Region.Ellipse -> {
            val topLeft = Offset(
                originX + (region.cx - region.rx) * side,
                originY + (region.cy - region.ry) * side,
            )
            val size = Size(region.rx * 2 * side, region.ry * 2 * side)
            drawOval(color = color, topLeft = topLeft, size = size)
            drawOval(color = outlineColor, topLeft = topLeft, size = size, style = stroke)
        }

        is Region.Rounded -> {
            val corner = CornerRadius(region.corner * region.w * side * 0.5f)
            val topLeft = Offset(originX + region.x * side, originY + region.y * side)
            val size = Size(region.w * side, region.h * side)
            drawRoundRect(color = color, topLeft = topLeft, size = size, cornerRadius = corner)
            drawRoundRect(color = outlineColor, topLeft = topLeft, size = size, cornerRadius = corner, style = stroke)
        }
    }
}

/** اختبار إصابة النقر: يعيد أقرب منطقة عضلية تحت النقطة (أو null). */
private fun hitTest(nx: Float, ny: Float, front: Boolean): MuscleGroup? {
    var best: Pair<MuscleGroup, Float>? = null
    muscleZonesFor(front).forEach { zone ->
        val regions = if (front) zone.front else zone.back
        regions.forEach { region ->
            val inside = when (region) {
                is Region.Ellipse -> {
                    val dx = (nx - region.cx) / region.rx
                    val dy = (ny - region.cy) / region.ry
                    dx * dx + dy * dy <= 1f
                }

                is Region.Rounded -> nx in region.x..(region.x + region.w) &&
                    ny in region.y..(region.y + region.h)
            }
            if (inside) {
                val cx = when (region) {
                    is Region.Ellipse -> region.cx
                    is Region.Rounded -> region.x + region.w / 2
                }
                val cy = when (region) {
                    is Region.Ellipse -> region.cy
                    is Region.Rounded -> region.y + region.h / 2
                }
                val dist = (nx - cx) * (nx - cx) + (ny - cy) * (ny - cy)
                val current = best
                if (current == null || dist < current.second) {
                    best = zone.muscle to dist
                }
            }
        }
    }
    return best?.first
}

/** أداة لاختبارات الواجهة: التحقق من أن كل عضلة لها منطقة في أحد الجانبين. */
internal fun musclesCoveredByMap(): Set<MuscleGroup> =
    muscleZones.map { it.muscle }.toSet()

/** يستخدم داخل اختبارات الوحدة للتأكد من تطابق الإحداثيات. */
internal fun zonesCount(front: Boolean): Int = muscleZonesFor(front).size
