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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.gymlog.nativeapp.data.WorkoutViewModel
import com.gymlog.nativeapp.domain.Exercise
import com.gymlog.nativeapp.domain.MuscleGroup
import com.gymlog.nativeapp.domain.formatKg
import com.gymlog.nativeapp.domain.formatSets
import com.gymlog.nativeapp.ui.components.BodyMap
import com.gymlog.nativeapp.ui.components.ExerciseCard
import com.gymlog.nativeapp.ui.theme.Palette
import java.util.concurrent.TimeUnit

@Composable
fun BodyMapScreen(
    viewModel: WorkoutViewModel,
    onExerciseClick: (Exercise) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected by viewModel.muscleSelection.collectAsStateWithLifecycle()
    val cards by viewModel.muscleExercises.collectAsStateWithLifecycle()
    val sessionStats by viewModel.sessionStats.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("body_map_screen"),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                Text(
                    text = "الجسم",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Palette.Ink,
                )
                Text(
                    text = "اضغط على العضلة، شوف الآلة، وسجّل العدات والكيلو.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Palette.InkSoft,
                )
            }
        }

        if (sessionStats.sets > 0) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Palette.GreenSoft)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("session_summary"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "جلسة اليوم",
                            style = MaterialTheme.typography.labelMedium,
                            color = Palette.Green,
                        )
                        Text(
                            text = "${formatSets(sessionStats.sets)} • ${formatKg(sessionStats.volumeKg)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Palette.Ink,
                        )
                    }
                    TextButton(onClick = { viewModel.finishSession() }) {
                        Text("إنهاء", color = Palette.Green)
                    }
                }
            }
        }

        item {
            BodyMap(
                selected = selected,
                onMuscleSelected = viewModel::selectMuscle,
                modifier = Modifier.padding(horizontal = 18.dp),
            )
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(MuscleGroup.entries.toList(), key = { it.id }) { muscle ->
                    val active = selected == muscle
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (active) Palette.Accent else Palette.SurfaceRaised)
                            .clickable { viewModel.selectMuscle(if (active) null else muscle) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = muscle.nameAr,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) androidx.compose.ui.graphics.Color.White else Palette.InkSoft,
                        )
                    }
                }
            }
        }

        if (selected == null) {
            item {
                EmptyStateCard(
                    title = "ابدأ باختيار عضلة",
                    body = "مثال: اضغط منطقة الصدر في الرسم أو زر «الصدر»، ورح تطلع لك الآلات وتمارينها مع عدّاد العدات والكيلو.",
                )
            }
        } else {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Palette.Accent),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "تمارين ${selected!!.nameAr}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Palette.Ink,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${cards.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Palette.InkFaint,
                    )
                }
            }

            items(cards, key = { it.exercise.id }) { card ->
                ExerciseCard(
                    exercise = card.exercise,
                    stats = card.stats,
                    todayStats = card.todayStats,
                    muscle = selected,
                    onClick = { onExerciseClick(card.exercise) },
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(title: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Palette.SurfaceRaised)
            .padding(18.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Palette.Ink)
        Spacer(Modifier.height(4.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = Palette.InkSoft)
    }
}

internal fun formatDate(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    return when {
        diff < TimeUnit.MINUTES.toMillis(1) -> "الآن"
        diff < TimeUnit.HOURS.toMillis(1) -> "${TimeUnit.MILLISECONDS.toMinutes(diff)} دقيقة"
        diff < TimeUnit.DAYS.toMillis(1) -> "${TimeUnit.MILLISECONDS.toHours(diff)} ساعة"
        else -> {
            val days = TimeUnit.MILLISECONDS.toDays(diff)
            if (days < 30) {
                "$days يوم"
            } else {
                val fmt = java.text.SimpleDateFormat("yyyy/MM/dd", java.util.Locale("ar"))
                fmt.format(java.util.Date(timestamp))
            }
        }
    }
}
