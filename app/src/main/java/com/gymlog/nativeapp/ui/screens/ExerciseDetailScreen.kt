package com.gymlog.nativeapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymlog.nativeapp.data.EquipmentCatalog
import com.gymlog.nativeapp.data.ExerciseCatalog
import com.gymlog.nativeapp.data.WorkoutViewModel
import com.gymlog.nativeapp.data.local.SetLogEntity
import com.gymlog.nativeapp.domain.Exercise
import com.gymlog.nativeapp.domain.MuscleRole
import com.gymlog.nativeapp.ui.components.BodyMap
import com.gymlog.nativeapp.ui.theme.PrimaryMuscleColor
import com.gymlog.nativeapp.util.WeightUnit

@Composable
fun ExerciseDetailScreen(
    viewModel: WorkoutViewModel,
    exercise: Exercise,
    onBack: () -> Unit,
    onOpenExercise: (Exercise) -> Unit,
) {
    var showLogDialog by remember { mutableStateOf(false) }
    var snackbar by remember { mutableStateOf<String?>(null) }
    val lastSetFlow = remember(exercise.id) { viewModel.lastSetFor(exercise.id) }
    val lastSet by lastSetFlow.collectAsStateWithLifecycle()
    val equipment = remember(exercise.equipmentId) {
        runCatching { EquipmentCatalog.get(exercise.equipmentId) }.getOrNull()
    }
    val alternatives = remember(exercise.id) { ExerciseCatalog.alternativesFor(exercise.id) }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) { Text("رجوع ›") }
            Spacer(Modifier.weight(1f))
        }
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp,
                end = 16.dp,
                bottom = 110.dp,
            ),
        ) {
            item {
                Text(exercise.nameAr, style = MaterialTheme.typography.headlineSmall)
                Text(
                    exercise.nameEn,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = listOfNotNull(
                        equipment?.nameAr,
                        exercise.difficulty.nameAr,
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            item { Spacer(Modifier.height(12.dp)) }
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("العضلات", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        exercise.muscles.forEach { target ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (target.role == MuscleRole.PRIMARY) PrimaryMuscleColor
                                            else MaterialTheme.colorScheme.secondary,
                                        ),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${target.muscle.nameAr} — ${target.role.nameAr}",
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "«استهداف مباشر» يعني أن العضلة هي المحور الأساسي للحركة، و«مساعدة» تعني أنها تشارك دون أن تكون الهدف. لا يوجد عزل كامل لأي عضلة.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        )
                    }
                }
            }
            item {
                Spacer(Modifier.height(10.dp))
                BodyMap(
                    selected = exercise.primaryMuscles.firstOrNull(),
                    onMuscleSelected = {},
                    highlightedPrimary = exercise.primaryMuscles,
                    highlightedSecondary = exercise.secondaryMuscles,
                )
            }
            item {
                SectionCard("خطوات الضبط") {
                    exercise.setupStepsAr.forEach { Text("• $it", style = MaterialTheme.typography.bodyLarge) }
                }
            }
            item {
                SectionCard("طريقة الأداء") {
                    exercise.executionStepsAr.forEachIndexed { index, step ->
                        Text("${index + 1}. $step", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            item {
                SectionCard("أخطاء شائعة") {
                    exercise.commonMistakesAr.forEach {
                        Text("• $it", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f),
                    ),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("سلامة", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(exercise.safetyNoteAr, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            item {
                lastSet?.let { last ->
                    SectionCard("آخر أداء") {
                        Text(
                            "${WeightUnit.KG.format(last.weightKg)} × ${last.reps} تكرار — ${formatDate(last.createdAt)}",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
            item {
                val secondary = alternatives.filterNot { it.id == exercise.id }
                if (secondary.isNotEmpty()) {
                    SectionCard("بدائل قريبة") {
                        secondary.take(4).forEach { alt ->
                            Text(
                                text = "• ${alt.nameAr} (${alt.difficulty.nameAr})",
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                                    .testTag("alternative_${alt.id}"),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            secondary.take(2).forEach { alt ->
                                TextButton(onClick = { onOpenExercise(alt) }) {
                                    Text(alt.nameAr)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Text(
                    text = "المعلومات إرشادية عامة وليست تشخيصًا أو برنامجًا شخصيًا. راجع مختصًا عند وجود إصابة أو حالة صحية.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }

        Box(Modifier.fillMaxWidth()) {
            Button(
                onClick = { showLogDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp)
                    .testTag("log_set_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Text("سجّل مجموعة", style = MaterialTheme.typography.titleMedium)
            }
        }
    }

    if (showLogDialog) {
        LogSetDialog(
            exercise = exercise,
            lastSet = lastSet,
            onDismiss = { showLogDialog = false },
            onSave = { weightKg, reps, note ->
                viewModel.logSet(
                    exercise = exercise,
                    weightKg = weightKg,
                    reps = reps,
                    note = note,
                    onSaved = {
                        showLogDialog = false
                        snackbar = "تم حفظ المجموعة محليًا."
                    },
                    onError = { snackbar = it },
                )
            },
        )
    }

    snackbar?.let { message ->
        Card(
            modifier = Modifier.padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(message, modifier = Modifier.weight(1f))
                TextButton(onClick = { snackbar = null }) { Text("حسنًا") }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            content()
        }
    }
}

@Composable
fun LogSetDialog(
    exercise: Exercise,
    lastSet: SetLogEntity?,
    onDismiss: () -> Unit,
    onSave: (Double, Int, String?) -> Unit,
) {
    var weight by remember { mutableStateOf(lastSet?.weightKg?.toString() ?: "") }
    var reps by remember { mutableStateOf(lastSet?.reps?.toString() ?: "") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل مجموعة — ${exercise.nameAr}") },
        text = {
            Column {
                lastSet?.let {
                    Text(
                        text = "آخر أداء: ${WeightUnit.KG.format(it.weightKg)} × ${it.reps}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("الوزن (كغ)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("weight_field"),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it },
                    label = { Text("التكرارات") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reps_field"),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("ملاحظة (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val w = weight.trim().replace(',', '.').toDoubleOrNull()
                    val r = reps.trim().toIntOrNull()
                    if (w == null || r == null) {
                        error = "أدخل رقمًا صحيحًا للوزن والتكرارات."
                    } else {
                        onSave(w, r, note)
                    }
                },
                modifier = Modifier.testTag("save_set_button"),
            ) { Text("حفظ") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        },
    )
}
