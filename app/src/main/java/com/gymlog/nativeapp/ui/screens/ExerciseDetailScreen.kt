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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymlog.nativeapp.data.EquipmentCatalog
import com.gymlog.nativeapp.data.ExerciseCatalog
import com.gymlog.nativeapp.data.WorkoutViewModel
import com.gymlog.nativeapp.data.local.SetLogEntity
import com.gymlog.nativeapp.domain.Exercise
import com.gymlog.nativeapp.domain.MuscleRole
import com.gymlog.nativeapp.domain.formatKg
import com.gymlog.nativeapp.domain.formatSets
import com.gymlog.nativeapp.ui.components.MachineArt
import com.gymlog.nativeapp.ui.components.MachineIllustration
import com.gymlog.nativeapp.ui.components.RolePill
import com.gymlog.nativeapp.ui.theme.Palette

@Composable
fun ExerciseDetailScreen(
    viewModel: WorkoutViewModel,
    exercise: Exercise,
    onBack: () -> Unit,
    onOpenExercise: (Exercise) -> Unit,
) {
    var showLogDialog by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    val lastSetFlow = remember(exercise.id) { viewModel.lastSetFor(exercise.id) }
    val lastSet by lastSetFlow.collectAsStateWithLifecycle()
    val statsFlow = remember(exercise.id) { viewModel.statsFor(exercise.id) }
    val stats by statsFlow.collectAsStateWithLifecycle()
    val todayFlow = remember(exercise.id) { viewModel.todayStatsFor(exercise.id) }
    val today by todayFlow.collectAsStateWithLifecycle()
    val historyFlow = remember(exercise.id) { viewModel.historyFor(exercise.id) }
    val history by historyFlow.collectAsStateWithLifecycle()

    val equipment = remember(exercise.equipmentId) {
        runCatching { EquipmentCatalog.get(exercise.equipmentId) }.getOrNull()
    }
    val alternatives = remember(exercise.id) { ExerciseCatalog.alternativesFor(exercise.id) }

    Box(Modifier.fillMaxSize().background(Palette.Background)) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 120.dp),
        ) {
            // ---- الهيدر: صورة الآلة أول شيء ----
            item {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(
                            onClick = onBack,
                            contentPadding = PaddingValues(horizontal = 4.dp),
                        ) {
                            Text("‹ رجوع", color = Palette.Accent)
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = equipment?.nameAr ?: "",
                            style = MaterialTheme.typography.labelMedium,
                            color = Palette.InkFaint,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    MachineIllustration(
                        art = MachineArt.forEquipment(exercise.equipmentId),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .clip(RoundedCornerShape(22.dp)),
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = exercise.nameAr,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Palette.Ink,
                    )
                    Text(
                        text = exercise.nameEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Palette.InkFaint,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        exercise.muscles.forEach { target ->
                            RolePill(target.role)
                        }
                    }
                }
            }

            // ---- العدّادات: أهم شيء ----
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BigStat(
                        value = formatSets(today.sets),
                        label = "عدات اليوم",
                        background = Palette.AccentSoft,
                        color = Palette.AccentDeep,
                        modifier = Modifier.weight(1f),
                    )
                    BigStat(
                        value = formatKg(today.volumeKg),
                        label = "كيلو اليوم",
                        background = Palette.GreenSoft,
                        color = Palette.Green,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BigStat(
                        value = formatSets(stats.sets),
                        label = "إجمالي العدات",
                        background = Palette.SurfaceSoft,
                        color = Palette.Ink,
                        modifier = Modifier.weight(1f),
                        small = true,
                    )
                    BigStat(
                        value = formatKg(stats.volumeKg),
                        label = "إجمالي الكيلو",
                        background = Palette.BlueSoft,
                        color = Palette.Blue,
                        modifier = Modifier.weight(1f),
                        small = true,
                    )
                    BigStat(
                        value = if (stats.bestWeightKg > 0) formatKg(stats.bestWeightKg) else "—",
                        label = "أعلى وزن",
                        background = Palette.AmberSoft,
                        color = Palette.Amber,
                        modifier = Modifier.weight(1f),
                        small = true,
                    )
                }
            }

            // ---- المجموعات المسجّلة (العدات والكيلو) ----
            item {
                SectionTitle("سجل المجموعات", trailing = "${history.size}")
            }
            if (history.isEmpty()) {
                item {
                    Text(
                        text = "ما سجّلت ولا مجموعة بعد. اضغط «سجّل مجموعة» تحت.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Palette.InkSoft,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                    )
                }
            } else {
                items(history.size) { index ->
                    val log = history[index]
                    SetRow(
                        index = history.size - index,
                        log = log,
                        onDelete = { viewModel.deleteSet(log.id) },
                    )
                }
            }

            // ---- العضلات ----
            item {
                SectionCard("العضلات المستهدفة") {
                    exercise.muscles.forEach { target ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp),
                        ) {
                            Box(
                                Modifier
                                    .size(9.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (target.role == MuscleRole.PRIMARY) Palette.Accent
                                        else Palette.Green,
                                    ),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${target.muscle.nameAr} — ${target.role.nameAr}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Palette.Ink,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "«مباشر» تعني أن العضلة محور الحركة، و«مساعدة» تشارك دون أن تكون الهدف. لا يوجد عزل كامل.",
                        style = MaterialTheme.typography.labelMedium,
                        color = Palette.InkFaint,
                    )
                }
            }

            // ---- كيف تستخدم الآلة ----
            item {
                SectionCard("ضبط الآلة") {
                    exercise.setupStepsAr.forEachIndexed { i, step ->
                        Text("${i + 1}. $step", style = MaterialTheme.typography.bodyLarge, color = Palette.Ink)
                    }
                }
            }
            item {
                SectionCard("طريقة الأداء") {
                    exercise.executionStepsAr.forEachIndexed { i, step ->
                        Text("${i + 1}. $step", style = MaterialTheme.typography.bodyLarge, color = Palette.Ink)
                    }
                }
            }
            item {
                SectionCard("أخطاء شائعة") {
                    exercise.commonMistakesAr.forEach {
                        Text("• $it", style = MaterialTheme.typography.bodyLarge, color = Palette.Ink)
                    }
                }
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Palette.AmberSoft)
                        .padding(14.dp),
                ) {
                    Text("سلامة", style = MaterialTheme.typography.titleMedium, color = Palette.Amber)
                    Spacer(Modifier.height(4.dp))
                    Text(exercise.safetyNoteAr, style = MaterialTheme.typography.bodyLarge, color = Palette.Ink)
                }
            }

            // ---- البدائل ----
            val secondary = alternatives.filterNot { it.id == exercise.id }
            if (secondary.isNotEmpty()) {
                item { SectionTitle("بدائل لو الآلة مشغولة") }
                items(secondary.take(3).size) { index ->
                    val alt = secondary[index]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Palette.Surface)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MachineIllustration(
                            art = MachineArt.forEquipment(alt.equipmentId),
                            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)),
                            compact = true,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            alt.nameAr,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Palette.Ink,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { onOpenExercise(alt) }) {
                            Text("افتح", color = Palette.Accent)
                        }
                    }
                }
            }
        }

        // ---- زر التسجيل ثابت أسفل ----
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Palette.Background.copy(alpha = 0.96f))
                .padding(18.dp),
        ) {
            Button(
                onClick = { showLogDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("log_set_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Palette.Accent),
            ) {
                Text("سجّل مجموعة", style = MaterialTheme.typography.titleMedium)
            }
            message?.let {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(it, style = MaterialTheme.typography.labelMedium, color = Palette.Green)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { message = null }) { Text("حسنًا") }
                }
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
                        message = "تم الحفظ: ${formatKg(weightKg)} × $reps"
                    },
                    onError = { message = it },
                )
            },
        )
    }
}

@Composable
private fun BigStat(
    value: String,
    label: String,
    background: androidx.compose.ui.graphics.Color,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    small: Boolean = false,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(background)
            .padding(horizontal = 12.dp, vertical = if (small) 8.dp else 12.dp),
    ) {
        Text(
            text = value,
            style = if (small) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = color.copy(alpha = 0.8f),
            maxLines = 1,
        )
    }
}

@Composable
private fun SetRow(index: Int, log: SetLogEntity, onDelete: () -> Unit) {
    val volume = log.weightKg * log.reps
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Palette.Surface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(50))
                .background(Palette.SurfaceSoft),
            contentAlignment = Alignment.Center,
        ) {
            Text("$index", style = MaterialTheme.typography.labelMedium, color = Palette.InkSoft)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "${formatKg(log.weightKg)} × ${log.reps} عدة",
                style = MaterialTheme.typography.titleMedium,
                color = Palette.Ink,
            )
            Text(
                text = "حجم: ${formatKg(volume)} • ${formatDate(log.createdAt)}",
                style = MaterialTheme.typography.labelMedium,
                color = Palette.InkFaint,
            )
        }
        TextButton(onClick = onDelete) {
            Text("حذف", color = Palette.InkFaint, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun SectionTitle(title: String, trailing: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Palette.Ink)
        Spacer(Modifier.weight(1f))
        trailing?.let {
            Text(it, style = MaterialTheme.typography.labelMedium, color = Palette.InkFaint)
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Palette.Surface)
            .padding(14.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Palette.Ink)
        Spacer(Modifier.height(6.dp))
        content()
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
        containerColor = Palette.Surface,
        title = { Text("سجّل مجموعة", color = Palette.Ink) },
        text = {
            Column {
                Text(exercise.nameAr, style = MaterialTheme.typography.labelLarge, color = Palette.Accent)
                Spacer(Modifier.height(10.dp))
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
                    label = { Text("عدد العدات (تكرارات)") },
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
                val w = weight.trim().replace(',', '.').toDoubleOrNull()
                val r = reps.trim().toIntOrNull()
                if (w != null && r != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "الحجم المحسوب: ${formatKg(w * r)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Palette.InkSoft,
                    )
                }
                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = weight.trim().replace(',', '.').toDoubleOrNull()
                    val r = reps.trim().toIntOrNull()
                    if (w == null || r == null) {
                        error = "أدخل رقمًا صحيحًا للوزن والعدات."
                    } else {
                        onSave(w, r, note)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Palette.Accent),
                modifier = Modifier.testTag("save_set_button"),
            ) { Text("حفظ") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = Palette.InkSoft) }
        },
    )
}
