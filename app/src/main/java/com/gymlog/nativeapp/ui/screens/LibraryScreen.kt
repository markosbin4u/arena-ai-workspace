package com.gymlog.nativeapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gymlog.nativeapp.data.EquipmentCatalog
import com.gymlog.nativeapp.data.ExerciseCatalog
import com.gymlog.nativeapp.data.TemplateCatalog
import com.gymlog.nativeapp.data.WorkoutViewModel
import com.gymlog.nativeapp.domain.Exercise
import com.gymlog.nativeapp.domain.MuscleGroup
import com.gymlog.nativeapp.ui.components.MachineArt
import com.gymlog.nativeapp.ui.components.MachineIllustration
import com.gymlog.nativeapp.ui.theme.Palette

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Palette.Background)
            .testTag("library_screen"),
    ) {
        Text(
            text = "المكتبة",
            style = MaterialTheme.typography.headlineMedium,
            color = Palette.Ink,
            modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Palette.SurfaceSoft)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            LibraryTab.entries.forEach { entry ->
                val active = tab == entry
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (active) Palette.Surface else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable { tab = entry }
                        .padding(vertical = 9.dp)
                        .testTag("library_tab_${entry.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = entry.label,
                        color = if (active) Palette.Ink else Palette.InkSoft,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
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
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            placeholder = { Text("ابحث عن تمرين أو جهاز", color = Palette.InkFaint) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
        )
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item {
                val scrollState = rememberScrollState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MuscleChip("الكل", muscleFilter == null) { onFilterChange(null) }
                    MuscleGroup.entries.forEach { muscle ->
                        MuscleChip(muscle.nameAr, muscleFilter == muscle) {
                            onFilterChange(if (muscleFilter == muscle) null else muscle)
                        }
                    }
                }
            }
            item {
                Text(
                    text = "${exercises.size} تمرينًا — كل واحدة معاها صورة الآلة",
                    style = MaterialTheme.typography.labelMedium,
                    color = Palette.InkFaint,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp),
                )
            }
            items(exercises, key = { it.id }) { exercise ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 3.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Palette.Surface)
                        .clickable { onExerciseClick(exercise) }
                        .padding(9.dp)
                        .testTag("library_exercise_${exercise.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MachineIllustration(
                        art = MachineArt.forEquipment(exercise.equipmentId),
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)),
                        compact = true,
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            exercise.nameAr,
                            style = MaterialTheme.typography.titleMedium,
                            color = Palette.Ink,
                        )
                        Text(
                            exercise.nameEn,
                            style = MaterialTheme.typography.labelMedium,
                            color = Palette.InkFaint,
                        )
                        Text(
                            text = exercise.primaryMuscles.joinToString("، ") { it.nameAr },
                            style = MaterialTheme.typography.labelMedium,
                            color = Palette.InkSoft,
                        )
                    }
                    Text("‹", style = MaterialTheme.typography.titleLarge, color = Palette.InkFaint)
                }
            }
        }
    }
}

@Composable
private fun MuscleChip(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (active) Palette.Accent else Palette.Surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) androidx.compose.ui.graphics.Color.White else Palette.InkSoft,
        )
    }
}

@Composable
private fun EquipmentLibrary() {
    var query by remember { mutableStateOf("") }
    val equipmentList = remember(query) {
        EquipmentCatalog.all.filter {
            query.isBlank() ||
                it.nameAr.contains(query.trim(), ignoreCase = true) ||
                it.nameEn.contains(query.trim(), ignoreCase = true)
        }
    }
    LazyColumn(
        contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                placeholder = { Text("ابحث عن جهاز", color = Palette.InkFaint) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )
        }
        items(equipmentList, key = { it.id }) { equipment ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Palette.Surface)
                    .padding(12.dp)
                    .testTag("equipment_card_${equipment.id}"),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MachineIllustration(
                        art = MachineArt.forEquipment(equipment.id),
                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)),
                        compact = true,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(equipment.nameAr, style = MaterialTheme.typography.titleMedium, color = Palette.Ink)
                        Text(equipment.nameEn, style = MaterialTheme.typography.labelMedium, color = Palette.InkFaint)
                        Text(
                            equipment.muscleHighlights.joinToString("، ") { it.nameAr },
                            style = MaterialTheme.typography.labelMedium,
                            color = Palette.Accent,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("الضبط", style = MaterialTheme.typography.labelLarge, color = Palette.Ink)
                equipment.setupStepsAr.forEach {
                    Text("• $it", style = MaterialTheme.typography.bodyMedium, color = Palette.InkSoft)
                }
                Spacer(Modifier.height(4.dp))
                Text("أخطاء شائعة", style = MaterialTheme.typography.labelLarge, color = Palette.Ink)
                equipment.commonMistakesAr.forEach {
                    Text("• $it", style = MaterialTheme.typography.bodyMedium, color = Palette.InkSoft)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "⚠ ${equipment.safetyNoteAr}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Palette.Amber,
                )
            }
        }
    }
}

@Composable
private fun TemplateLibrary(onExerciseClick: (Exercise) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(TemplateCatalog.all, key = { it.id }) { template ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Palette.Surface)
                    .padding(14.dp)
                    .testTag("template_card_${template.id}"),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(template.nameAr, style = MaterialTheme.typography.titleMedium, color = Palette.Ink, modifier = Modifier.weight(1f))
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Palette.AccentSoft)
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    ) {
                        Text(
                            "${template.daysPerWeek} أيام",
                            style = MaterialTheme.typography.labelMedium,
                            color = Palette.AccentDeep,
                        )
                    }
                }
                Text(template.descriptionAr, style = MaterialTheme.typography.bodyMedium, color = Palette.InkSoft)
                Spacer(Modifier.height(8.dp))
                template.days.forEach { day ->
                    Text("— ${day.titleAr}", style = MaterialTheme.typography.labelLarge, color = Palette.Accent)
                    day.items.forEach { item ->
                        val exercise = runCatching { ExerciseCatalog.get(item.exerciseId) }.getOrNull()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { exercise?.let(onExerciseClick) }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = exercise?.nameAr ?: item.exerciseId,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Palette.Ink,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "${item.sets}×${item.repMin}-${item.repMax}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Palette.InkFaint,
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
                Text(
                    "أرقام إرشادية قابلة للتعديل، وليست وصفة شخصية.",
                    style = MaterialTheme.typography.labelMedium,
                    color = Palette.InkFaint,
                )
            }
        }
    }
}
