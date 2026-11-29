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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymlog.nativeapp.data.WorkoutViewModel
import com.gymlog.nativeapp.domain.formatKg
import com.gymlog.nativeapp.domain.formatSets
import com.gymlog.nativeapp.ui.components.MachineArt
import com.gymlog.nativeapp.ui.components.MachineIllustration
import com.gymlog.nativeapp.ui.theme.Palette

@Composable
fun HistoryScreen(viewModel: WorkoutViewModel, modifier: Modifier = Modifier) {
    val history by viewModel.history.collectAsStateWithLifecycle()
    val total by viewModel.totalStats.collectAsStateWithLifecycle()
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Palette.Background)
            .testTag("history_screen"),
    ) {
        Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "السجل",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Palette.Ink,
                    modifier = Modifier.weight(1f),
                )
                if (history.isNotEmpty()) {
                    TextButton(onClick = { confirmClear = true }) {
                        Text("مسح الكل", color = Palette.InkFaint)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryChip(
                    value = formatSets(total.sets),
                    label = "إجمالي العدات",
                    bg = Palette.BlueSoft,
                    fg = Palette.Blue,
                    modifier = Modifier.weight(1f),
                )
                SummaryChip(
                    value = formatKg(total.volumeKg),
                    label = "إجمالي الكيلو",
                    bg = Palette.AccentSoft,
                    fg = Palette.AccentDeep,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(10.dp))
        }

        if (history.isEmpty()) {
            Column(Modifier.padding(18.dp)) {
                Text("ما فيه ولا مجموعة مسجّلة.", style = MaterialTheme.typography.titleMedium, color = Palette.Ink)
                Spacer(Modifier.height(4.dp))
                Text(
                    "افتح تمرينًا من الجسم أو المكتبة واضغط «سجّل مجموعة».",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Palette.InkSoft,
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(history, key = { it.id }) { log ->
                    val equipmentId = com.gymlog.nativeapp.data.ExerciseCatalog
                        .all.firstOrNull { it.id == log.exerciseId }?.equipmentId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Palette.Surface)
                            .padding(10.dp)
                            .testTag("history_row_${log.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MachineIllustration(
                            art = equipmentId?.let { MachineArt.forEquipment(it) } ?: MachineArt.FLOOR_MAT,
                            modifier = Modifier.size(54.dp).clip(RoundedCornerShape(11.dp)),
                            compact = true,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(log.exerciseNameAr, style = MaterialTheme.typography.titleMedium, color = Palette.Ink)
                            Text(
                                text = "${formatKg(log.weightKg)} × ${log.reps} عدة",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Palette.Ink,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "حجم: ${formatKg(log.weightKg * log.reps)} • ${formatDate(log.createdAt)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Palette.InkFaint,
                            )
                        }
                        TextButton(onClick = { viewModel.deleteSet(log.id) }) {
                            Text("حذف", color = Palette.InkFaint, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            containerColor = Palette.Surface,
            title = { Text("مسح كل السجل؟", color = Palette.Ink) },
            text = { Text("سيُحذف كل سجل المجموعات من هذا الجهاز نهائيًا.", color = Palette.InkSoft) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearHistory()
                        confirmClear = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Palette.Accent),
                ) { Text("امسح") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("إلغاء", color = Palette.InkSoft) }
            },
        )
    }
}

@Composable
private fun SummaryChip(
    value: String,
    label: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = fg, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.8f))
    }
}
