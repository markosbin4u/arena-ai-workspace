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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymlog.nativeapp.data.ExerciseCatalog
import com.gymlog.nativeapp.data.TemplateCatalog
import com.gymlog.nativeapp.data.WorkoutViewModel
import com.gymlog.nativeapp.domain.Exercise
import com.gymlog.nativeapp.domain.formatKg
import com.gymlog.nativeapp.domain.formatSets
import com.gymlog.nativeapp.ui.components.MachineArt
import com.gymlog.nativeapp.ui.components.MachineIllustration
import com.gymlog.nativeapp.ui.theme.Palette

@Composable
fun HomeScreen(
    viewModel: WorkoutViewModel,
    onOpenTemplates: () -> Unit,
    onOpenExercise: (Exercise) -> Unit,
    modifier: Modifier = Modifier,
) {
    val total by viewModel.totalStats.collectAsStateWithLifecycle()
    val session by viewModel.sessionStats.collectAsStateWithLifecycle()
    val active by viewModel.activeSession.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize().background(Palette.Background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp)) {
                Text("GymLog", style = MaterialTheme.typography.headlineMedium, color = Palette.Ink)
                Text(
                    text = "كل آلة بصورتها، وكل مجموعة بعدّتها وكيلوها.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Palette.InkSoft,
                )
            }
        }

        item {
            Row(
                Modifier.padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatTile(
                    value = formatSets(total.sets),
                    label = "إجمالي العدات",
                    bg = Palette.BlueSoft,
                    fg = Palette.Blue,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    value = formatKg(total.volumeKg),
                    label = "إجمالي الكيلو",
                    bg = Palette.AccentSoft,
                    fg = Palette.AccentDeep,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (active.active) {
            item {
                Row(
                    Modifier
                        .padding(horizontal = 18.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Palette.GreenSoft)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("جلسة جارية", style = MaterialTheme.typography.labelMedium, color = Palette.Green)
                        Text(
                            "${formatSets(session.sets)} • ${formatKg(session.volumeKg)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Palette.Ink,
                        )
                    }
                    Text(
                        "إنهاء",
                        style = MaterialTheme.typography.labelLarge,
                        color = Palette.Green,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Palette.Surface)
                            .clickable { viewModel.finishSession() }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }

        item {
            Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 4.dp)) {
                Text("ابدأ بآلة", style = MaterialTheme.typography.titleLarge, color = Palette.Ink)
                Spacer(Modifier.height(6.dp))
            }
        }

        items(ExerciseCatalog.all.take(6), key = { "home_" + it.id }) { exercise ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Palette.Surface)
                    .clickable { onOpenExercise(exercise) }
                    .padding(9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MachineIllustration(
                    art = MachineArt.forEquipment(exercise.equipmentId),
                    modifier = Modifier.size(58.dp).clip(RoundedCornerShape(12.dp)),
                    compact = true,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(exercise.nameAr, style = MaterialTheme.typography.titleMedium, color = Palette.Ink)
                    Text(
                        exercise.nameEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = Palette.InkFaint,
                    )
                }
                Text("‹", style = MaterialTheme.typography.titleLarge, color = Palette.InkFaint)
            }
        }

        item {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                Text("قوالب جاهزة", style = MaterialTheme.typography.titleLarge, color = Palette.Ink)
            }
        }
        items(TemplateCatalog.all, key = { it.id }) { template ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Palette.Surface)
                    .clickable(onClick = onOpenTemplates)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(template.nameAr, style = MaterialTheme.typography.titleMedium, color = Palette.Ink)
                    Text(
                        template.descriptionAr,
                        style = MaterialTheme.typography.labelMedium,
                        color = Palette.InkSoft,
                    )
                }
                Box(
                    Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Palette.AccentSoft)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        "${template.daysPerWeek} أيام",
                        style = MaterialTheme.typography.labelMedium,
                        color = Palette.AccentDeep,
                    )
                }
            }
        }

        item {
            Text(
                text = "أداة تعليم وتتبّع فقط — ليست طبيبًا ولا مدربًا شخصيًا. أوقف التمرين عند الألم الحاد أو الدوخة.",
                style = MaterialTheme.typography.labelMedium,
                color = Palette.InkFaint,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun StatTile(
    value: String,
    label: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .padding(14.dp),
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = fg, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.8f))
    }
}
