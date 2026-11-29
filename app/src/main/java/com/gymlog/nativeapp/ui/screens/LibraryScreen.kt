package com.gymlog.nativeapp.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.gymlog.nativeapp.data.EquipmentCatalog
import com.gymlog.nativeapp.data.ExerciseCatalog
import com.gymlog.nativeapp.data.TemplateCatalog
import com.gymlog.nativeapp.data.WorkoutViewModel
import com.gymlog.nativeapp.domain.Exercise
import com.gymlog.nativeapp.domain.MuscleGroup

private enum class LibraryTab(val label: String) {
    EXERCISES("تمارين"),
    EQUIPMENT("أجهزة"),
    PLANS("خطط"),
}

@Composable
fun LibraryScreen(
    viewModel: WorkoutViewModel,
    onExerciseClick: (Exercise) -> Unit,
    modifier: Modifier = Modifier,
) {
    var tab by remember { mutableStateOf(LibraryTab.EXERCISES) }
    var muscleFilter by remember { mutableStateOf<MuscleGroup?>(null) }

    Column(modifier = modifier.fillMaxSize().testTag("library_screen")) {
        Text(
            text = "المكتبة",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    RoundedCornerShape(22.dp),
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            LibraryTab.entries.forEach { entry ->
                val active = tab == entry
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (active) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent,
                        )
                        .clickable { tab = entry }
                        .padding(vertical = 8.dp)
                        .testTag("library_tab_${entry.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = entry.label,
                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        when (tab) {
            LibraryTab.EXERCISES -> ExerciseLibrary(
                viewModel = viewModel,
                muscleFilter = muscleFilter,
                onFilterChange = { muscleFilter = it },
                onExerciseClick = onExerciseClick,
            )

            LibraryTab.EQUIPMENT -> EquipmentLibrary()

            LibraryTab.PLANS -> TemplateLibrary(onExerciseClick = onExerciseClick)
        }
    }
}

@Composable
private fun ExerciseLibrary(
    viewModel: WorkoutViewModel,
    muscleFilter: MuscleGroup?,
    onFilterChange: (MuscleGroup?) -> Unit,
    onExerciseClick: (Exercise) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val exercises = remember(muscleFilter, query) {
        ExerciseCatalog.all
            .filter { muscleFilter == null || it.targets(muscleFilter) }
            .filter {
                query.isBlank() ||
                    it.nameAr.contains(query.trim(), ignoreCase = true) ||
                    it.nameEn.contains(query.trim(), ignoreCase = true) ||
                    it.aliases.any { alias -> alias.contains(query.trim(), ignoreCase = true) }
            }
    }

    Column(Modifier.fillMaxSize()) {
        androidx.compose.material3.OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("ابحث بالعربية أو الإنجليزية") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
        )
        LazyColumn(
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item {
                val scrollState = rememberScrollState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChipCompat(
                        label = "الكل",
                        selected = muscleFilter == null,
                        onClick = { onFilterChange(null) },
                    )
                    MuscleGroup.entries.forEach { muscle ->
                        FilterChipCompat(
                            label = muscle.nameAr,
                            selected = muscleFilter == muscle,
                            onClick = { onFilterChange(if (muscleFilter == muscle) null else muscle) },
                        )
                    }
                }
            }
            item {
                Text(
                    text = "${exercises.size} تمرينًا",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
            items(exercises, key = { it.id }) { exercise ->
                ExerciseRow(exercise = exercise, onClick = { onExerciseClick(exercise) })
            }
        }
    }
}


@Composable
private fun FilterChipCompat(label: String, selected: Boolean, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(label) },
        modifier = Modifier.testTag("filter_$label"),
    )
}

@Composable
private fun ExerciseRow(exercise: Exercise, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("library_exercise_${exercise.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(exercise.nameAr, style = MaterialTheme.typography.titleMedium)
            Text(
                exercise.nameEn,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
            val equipment = runCatching { EquipmentCatalog.get(exercise.equipmentId) }.getOrNull()
            Text(
                text = listOfNotNull(
                    equipment?.nameAr,
                    exercise.difficulty.nameAr,
                    "${exercise.primaryMuscles.joinToString("، ") { it.nameAr }}",
                ).joinToString(" • "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
            )
        }
        Text(
            text = "‹",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
        )
    }
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
    )
}

@Composable
private fun EquipmentLibrary() {
    var query by remember { mutableStateOf("") }
    val equipmentList = remember(query) {
        EquipmentCatalog.all.filter {
            query.isBlank() || it.nameAr.contains(query.trim(), ignoreCase = true) ||
                it.nameEn.contains(query.trim(), ignoreCase = true)
        }
    }
    LazyColumn(
        contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            androidx.compose.material3.OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("ابحث عن جهاز") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
            )
        }
        items(equipmentList, key = { it.id }) { equipment ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("equipment_card_${equipment.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(equipment.nameAr, style = MaterialTheme.typography.titleMedium)
                    Text(
                        equipment.nameEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "العضلات: " + equipment.muscleHighlights.joinToString("، ") { it.nameAr },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("الضبط:", style = MaterialTheme.typography.labelLarge)
                    equipment.setupStepsAr.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                    Spacer(Modifier.height(4.dp))
                    Text("أخطاء شائعة:", style = MaterialTheme.typography.labelLarge)
                    equipment.commonMistakesAr.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "⚠ ${equipment.safetyNoteAr}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
        }
    }
}

@Composable
private fun TemplateLibrary(onExerciseClick: (Exercise) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(TemplateCatalog.all, key = { it.id }) { template ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("template_card_${template.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(template.nameAr, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text(
                            text = "${template.daysPerWeek} أيام في الأسبوع",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(template.nameEn, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Spacer(Modifier.height(6.dp))
                    Text(template.goalAr, style = MaterialTheme.typography.bodyMedium)
                    Text(template.descriptionAr, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    template.days.forEach { day ->
                        Text("— ${day.titleAr} (${day.focusAr})", style = MaterialTheme.typography.labelLarge)
                        day.items.forEach { item ->
                            val exercise = runCatching { ExerciseCatalog.get(item.exerciseId) }.getOrNull()
                            Text(
                                text = "• ${exercise?.nameAr ?: item.exerciseId} — ${item.sets}×${item.repMin}-${item.repMax}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .clickable {
                                        exercise?.let(onExerciseClick)
                                    }
                                    .padding(vertical = 1.dp),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                    Text(
                        text = "الأرقام إرشادية للبالغين الأصحاء وقابلة للتعديل، وليست وصفة شخصية.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    )
                }
            }
        }
    }
}
