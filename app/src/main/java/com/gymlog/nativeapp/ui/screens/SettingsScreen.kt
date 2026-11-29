package com.gymlog.nativeapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.gymlog.nativeapp.data.WorkoutViewModel
import com.gymlog.nativeapp.util.WeightUnit

@Composable
fun SettingsScreen(viewModel: WorkoutViewModel, modifier: Modifier = Modifier) {
    var unit by remember { mutableStateOf(WeightUnit.KG) }
    var showSafety by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { Text("الإعدادات", style = MaterialTheme.typography.titleLarge) }
        item {
            SettingsCard("وحدة الوزن") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WeightUnit.entries.forEach { option ->
                        FilterChip(
                            selected = option == unit,
                            onClick = { unit = option },
                            label = { Text(option.labelAr) },
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "التخزين دائمًا بالكيلوغرام؛ تغيير الوحدة يؤثر في العرض فقط حتى لا تختلط السجلات.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
            }
        }
        item {
            SettingsCard("السلامة") {
                Text(
                    "أوقف التمرين عند ألم حاد أو دوخة أو ضيق نفس غير معتاد، واطلب تقييمًا طبيًا. التطبيق لا يشخّص ولا يصف علاجًا.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(6.dp))
                TextButton(onClick = { showSafety = true }, modifier = Modifier.testTag("open_safety")) {
                    Text("عرض إرشادات السلامة الكاملة")
                }
            }
        }
        item {
            SettingsCard("الخصوصية والبيانات") {
                Text(
                    "كل البيانات (السجلات والتفضيلات) تُحفظ على جهازك فقط. لا يوجد حساب، ولا مزامنة سحابية، ولا رفع لأي بيانات.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "النسخ الاحتياطي يتم عبر نظام أندرويد إن كان مفعّلًا على جهازك.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                )
            }
        }
        item {
            SettingsCard("عن التطبيق") {
                Text("GymLog 0.1.0 — نموذج أولي (MVP).", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "60 تمرينًا و30 جهازًا و3 قوالب تدريب. المحتوى مبني على مراجع عامة للبالغين الأصحاء وقابل للمراجعة قبل النشر.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(6.dp))
                TextButton(onClick = { showAbout = true }) { Text("حدود المحتوى والمصادر") }
            }
        }
    }

    if (showSafety) {
        AlertDialog(
            onDismissRequest = { showSafety = false },
            title = { Text("علامات تستدعي إيقاف التمرين") },
            text = {
                Column {
                    listOf(
                        "ألم أو ضغط في الصدر.",
                        "إغماء أو دوار شديد.",
                        "ضيق نفس غير معتاد.",
                        "ألم حاد أو متزايد في مفصل أو عضلة.",
                        "خدر أو ضعف مفاجئ.",
                        "تورم غير معتاد.",
                    ).forEach { Text("• $it", style = MaterialTheme.typography.bodyLarge) }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "هذه قائمة توعوية غير تشخيصية. في حالة الطوارئ اطلب خدمات الطوارئ المحلية.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = { TextButton(onClick = { showSafety = false }) { Text("فهمت") } },
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("حدود المحتوى") },
            text = {
                Column {
                    Text(
                        "المحتوى مرجع تثقيفي عام للبالغين الأصحاء. ليس تعليمات طبية ولا برنامجًا شخصيًا، ولا يقيس نمو العضلات. الخريطة رسم توضيحي للتصفح فقط.",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "المراجع: ACSM، WHO، ISSN، AASM، NHS، ACE/ExRx للاسترشاد فقط. لا تُضمّن صور أو فيديوهات من هذه المصادر دون ترخيص.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("إغلاق") } },
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}
