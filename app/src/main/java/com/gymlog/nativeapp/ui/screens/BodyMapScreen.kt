package com.gymlog.nativeapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymlog.nativeapp.data.ExerciseCardState
import com.gymlog.nativeapp.data.WorkoutViewModel
import com.gymlog.nativeapp.domain.Exercise
import com.gymlog.nativeapp.domain.MuscleGroup
import com.gymlog.nativeapp.domain.MuscleRole
import com.gymlog.nativeapp.ui.components.BodyMap
import com.gymlog.nativeapp.ui.theme.PrimaryMuscleColor
import com.gymlog.nativeapp.util.WeightUnit
import java.util.concurrent.TimeUnit

@Composable
fun BodyMapScreen(
    viewModel: WorkoutViewModel,
    onExerciseClick: (Exercise) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected by viewModel.muscleSelection.collectAsStateWithLifecycle()
    val cards by viewModel.muscleExercises.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("body_map_screen"),
        contentPadding = PaddingValues(bottom = 96.dp),
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    text = "خريطة العضلات",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "اضغط على عضلة لعرض تمارينها وسجل أدائك.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
            }
        }
        item {
            BodyMap(
                selected = selected,
                onMuscleSelected = viewModel::selectMuscle,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        if (selected != null) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "تمارين ${selected!!.nameAr}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    TextButton(onClick = { viewModel.selectMuscle(null) }) {
                        Text("إلغاء الاختيار")
                    }
                }
            }
            items(cards, key = { it.exercise.id }) { card ->
                MuscleExerciseCard(
                    card = card,
                    muscle = selected!!,
                    onClick = { onExerciseClick(card.exercise) },
                )
            }
            if (cards.isEmpty()) {
                item {
                    Text(
                        text = "لا توجد تمارين مسجلة لهذه العضلة بعد.",
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MuscleExerciseCard(
    card: ExerciseCardState,
    muscle: MuscleGroup,
    onClick: () -> Unit,
) {
    val exercise = card.exercise
    val role = exercise.roleIn(muscle)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onClick)
            .testTag("exercise_card_${exercise.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = exercise.nameAr,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                RoleBadge(
                    text = when (role) {
                        MuscleRole.PRIMARY -> "استهداف مباشر"
                        MuscleRole.SECONDARY -> "عضلة مساعدة"
                        MuscleRole.STABILIZER -> "عضلة مثبّتة"
                        null -> "تمرين ذو صلة"
                    },
                    isPrimary = role == MuscleRole.PRIMARY,
                )
            }
            Text(
                text = exercise.nameEn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "العضلات الرئيسية: " + exercise.primaryMuscles
                    .joinToString("، ") { it.nameAr },
                style = MaterialTheme.typography.bodyMedium,
            )
            if (exercise.secondaryMuscles.isNotEmpty()) {
                Text(
                    text = "العضلات المساعدة: " + exercise.secondaryMuscles
                        .joinToString("، ") { it.nameAr },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                )
            }
            card.lastSet?.let { last ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "آخر أداء: ${WeightUnit.KG.format(last.weightKg)} × ${last.reps} تكرار — ${formatDate(last.createdAt)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
fun RoleBadge(text: String, isPrimary: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isPrimary) PrimaryMuscleColor.copy(alpha = 0.15f)
                else MaterialTheme.colorScheme.surfaceVariant,
            )
            .padding(horizontal = 10.dp, vertical = 2.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isPrimary) PrimaryMuscleColor else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun MuscleChip(muscle: MuscleGroup, role: MuscleRole) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    if (role == MuscleRole.PRIMARY) PrimaryMuscleColor
                    else MaterialTheme.colorScheme.secondary,
                ),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = muscle.nameAr,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

internal fun formatDate(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    return when {
        diff < TimeUnit.MINUTES.toMillis(1) -> "الآن"
        diff < TimeUnit.HOURS.toMillis(1) ->
            "${TimeUnit.MILLISECONDS.toMinutes(diff)} دقيقة"
        diff < TimeUnit.DAYS.toMillis(1) ->
            "${TimeUnit.MILLISECONDS.toHours(diff)} ساعة"
        else -> {
            val days = TimeUnit.MILLISECONDS.toDays(diff)
            if (days < 30) "$days يوم" else {
                val fmt = java.text.SimpleDateFormat("yyyy/MM/dd", java.util.Locale("ar"))
                fmt.format(java.util.Date(timestamp))
            }
        }
    }
}
