package com.gymlog.nativeapp.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import com.gymlog.nativeapp.data.WorkoutViewModel
import com.gymlog.nativeapp.ui.theme.Palette

@Composable
fun SettingsScreen(viewModel: WorkoutViewModel, modifier: Modifier = Modifier) {
    var showSafety by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Palette.Background)
            .testTag("settings_screen"),
        contentPadding = PaddingValues(18.dp, 14.dp, 18.dp, 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { Text("الإعدادات", style = MaterialTheme.typography.headlineMedium, color = Palette.Ink) }

        item {
            SettingsCard("وحدات القياس") {
                Text(
                    "الوزن يُحفظ بالكيلوغرام دائمًا. ما فيه تحويل مخفي يغيّر سجلاتك.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Palette.InkSoft,
                )
            }
        }
        item {
            SettingsCard("السلامة") {
                Text(
                    "أوقف التمرين عند ألم حاد أو دوخة أو ضيق نفس غير معتاد، واطلب تقييمًا طبيًا.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Palette.Ink,
                )
                TextButton(onClick = { showSafety = true }) {
                    Text("علامات الإيقاف", color = Palette.Accent)
                }
            }
        }
        item {
            SettingsCard("الخصوصية") {
                Text(
                    "السجلات كلها على جهازك فقط: بلا حساب، بلا سحابة، بلا رفع لأي بيانات.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Palette.Ink,
                )
            }
        }
        item {
            SettingsCard("عن التطبيق") {
                Text("GymLog 0.1.0 — نموذج أولي.", style = MaterialTheme.typography.bodyMedium, color = Palette.Ink)
                Text(
                    "60 تمرينًا و30 جهازًا و3 قوالب. رسومات الأجهزة مرسومة داخل التطبيق — ما فيه صور من الإنترنت.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Palette.InkSoft,
                )
                TextButton(onClick = { showAbout = true }) {
                    Text("حدود المحتوى", color = Palette.Accent)
                }
            }
        }
    }

    if (showSafety) {
        AlertDialog(
            onDismissRequest = { showSafety = false },
            containerColor = Palette.Surface,
            title = { Text("علامات تستدعي إيقاف التمرين", color = Palette.Ink) },
            text = {
                Column {
                    listOf(
                        "ألم أو ضغط في الصدر.",
                        "إغماء أو دوار شديد.",
                        "ضيق نفس غير معتاد.",
                        "ألم حاد أو متزايد في مفصل أو عضلة.",
                        "خدر أو ضعف مفاجئ.",
                    ).forEach {
                        Text("• $it", style = MaterialTheme.typography.bodyLarge, color = Palette.Ink)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "قائمة توعوية غير تشخيصية. في الطوارئ اطلب خدمات الطوارئ المحلية.",
                        style = MaterialTheme.typography.labelMedium,
                        color = Palette.InkSoft,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showSafety = false }) { Text("فهمت", color = Palette.Accent) }
            },
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            containerColor = Palette.Surface,
            title = { Text("حدود المحتوى", color = Palette.Ink) },
            text = {
                Column {
                    Text(
                        "المحتوى تعليمي عام للبالغين الأصحاء. لا يشخّص ولا يعالج ولا يقيس نمو العضلات. الخريطة والرسومات توضيحية للتصفح.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Palette.Ink,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "لا صور أو فيديوهات مأخوذة من الإنترنت. كل الرسومات متجهية مكتوبة داخل الكود.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Palette.InkSoft,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) { Text("إغلاق", color = Palette.Accent) }
            },
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Palette.SurfaceRaised)
            .padding(16.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = Palette.Ink)
        Spacer(Modifier.height(4.dp))
        content()
    }
}
