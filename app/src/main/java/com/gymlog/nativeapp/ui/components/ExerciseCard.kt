package com.gymlog.nativeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gymlog.nativeapp.domain.Exercise
import com.gymlog.nativeapp.domain.MuscleGroup
import com.gymlog.nativeapp.domain.MuscleRole
import com.gymlog.nativeapp.domain.WorkoutStats
import com.gymlog.nativeapp.domain.formatKg
import com.gymlog.nativeapp.domain.formatSets
import com.gymlog.nativeapp.ui.theme.Palette

/**
 * بطاقة تمرين: صورة الجهاز + الاسم + عدّادات العدات والكيلو.
 * هذه البطاقة هي «الواجهة الأساسية» التي طلبها المستخدم:
 * يشوف الآلة، ويعرف كم عدة وكم كيلو عمل قبل وكم عمل اليوم.
 */
@Composable
fun ExerciseCard(
    exercise: Exercise,
    stats: WorkoutStats,
    todayStats: WorkoutStats,
    muscle: MuscleGroup? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val role = muscle?.let { exercise.roleIn(it) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Palette.Surface)
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag("exercise_card_${exercise.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MachineIllustration(
            art = MachineArt.forEquipment(exercise.equipmentId),
            modifier = Modifier
                .size(width = 92.dp, height = 92.dp)
                .clip(RoundedCornerShape(14.dp)),
            compact = true,
        )

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = exercise.nameAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = Palette.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (role != null) {
                    Spacer(Modifier.width(6.dp))
                    RolePill(role)
                }
            }
            Text(
                text = exercise.nameEn,
                style = MaterialTheme.typography.labelMedium,
                color = Palette.InkFaint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MetricPill(
                    value = formatSets(stats.sets),
                    label = "الإجمالي",
                    tint = Palette.BlueSoft,
                    valueColor = Palette.Blue,
                )
                MetricPill(
                    value = formatKg(stats.volumeKg),
                    label = "إجمالي الكيلو",
                    tint = Palette.AccentSoft,
                    valueColor = Palette.AccentDeep,
                )
            }

            if (todayStats.sets > 0) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "اليوم: ${formatSets(todayStats.sets)} • ${formatKg(todayStats.volumeKg)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Palette.Green,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Text(
            text = "‹",
            style = MaterialTheme.typography.headlineSmall,
            color = Palette.InkFaint,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}

@Composable
fun MetricPill(
    value: String,
    label: String,
    tint: androidx.compose.ui.graphics.Color,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(tint)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = valueColor,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = valueColor.copy(alpha = 0.75f),
            maxLines = 1,
        )
    }
}

@Composable
fun RolePill(role: MuscleRole) {
    val (text, bg, fg) = when (role) {
        MuscleRole.PRIMARY -> Triple("مباشر", Palette.AccentSoft, Palette.AccentDeep)
        MuscleRole.SECONDARY -> Triple("مساعدة", Palette.GreenSoft, Palette.Green)
        MuscleRole.STABILIZER -> Triple("مثبّتة", Palette.SurfaceSoft, Palette.InkSoft)
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = fg)
    }
}
