package com.gymlog.nativeapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymlog.nativeapp.R
import com.gymlog.nativeapp.data.TemplateCatalog
import com.gymlog.nativeapp.data.WorkoutViewModel
import com.gymlog.nativeapp.domain.Exercise
import com.gymlog.nativeapp.domain.formatKg
import com.gymlog.nativeapp.domain.formatSets
import com.gymlog.nativeapp.ui.components.EquipmentPhoto
import com.gymlog.nativeapp.ui.theme.Palette

@Composable
fun HomeScreen(
    viewModel: WorkoutViewModel,
    onOpenTemplates: () -> Unit,
    onOpenExercise: (Exercise) -> Unit,
    onOpenBodyMap: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val total by viewModel.totalStats.collectAsStateWithLifecycle()
    val session by viewModel.sessionStats.collectAsStateWithLifecycle()
    val active by viewModel.activeSession.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Palette.Background)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            HomeHeader()
        }

        // ---------- Hero ----------
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(210.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .testTag("hero_card"),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.hero_gym),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0f to Palette.BackgroundDeep.copy(alpha = 0.15f),
                                0.55f to Palette.BackgroundDeep.copy(alpha = 0.85f),
                                1f to Palette.BackgroundDeep.copy(alpha = 0.97f),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(horizontal = 18.dp)
                        .width(190.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    Text(
                        text = if (active.active) "جلسة جارية" else "مرحبًا بك!",
                        style = MaterialTheme.typography.titleLarge,
                        color = Palette.Ink,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (active.active) {
                            "${formatSets(session.sets)} • ${formatKg(session.volumeKg)}"
                        } else {
                            "خلّينا نبدأ رحلتك نحو جسم أقوى 💪"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Palette.InkSoft,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(Palette.Accent)
                            .clickable {
                                if (active.active) viewModel.finishSession() else onOpenBodyMap()
                            }
                            .padding(horizontal = 20.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (active.active) "إنهاء الجلسة" else "ابدأ التمرين",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (active.active) "■" else "▶", color = Color.White, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // ---------- 2×2 tiles ----------
        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NavTile("خريطة العضلات", "◉", Palette.AccentSoft, Palette.Accent, Modifier.weight(1f), onOpenBodyMap)
                    NavTile("التمارين", "▤", Palette.BlueSoft, Palette.Blue, Modifier.weight(1f), onOpenLibrary)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NavTile("سجل الأداء", "▦", Palette.AmberSoft, Palette.Amber, Modifier.weight(1f), onOpenHistory)
                    NavTile("خطط التدريب", "▣", Palette.GreenSoft, Palette.Green, Modifier.weight(1f), onOpenTemplates)
                }
            }
        }

        // ---------- إحصائياتك ----------
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Palette.SurfaceRaised)
                    .border(1.dp, Palette.Border, RoundedCornerShape(20.dp))
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("📈", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(6.dp))
                    Text("إحصائياتك", style = MaterialTheme.typography.titleMedium, color = Palette.Ink)
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatColumn(
                        value = formatSets(total.sets),
                        label = "إجمالي العدات",
                        accent = Palette.Accent,
                        modifier = Modifier.weight(1f),
                    )
                    Divider()
                    StatColumn(
                        value = formatKg(total.volumeKg),
                        label = "إجمالي الكيلو",
                        accent = Palette.Amber,
                        modifier = Modifier.weight(1f),
                    )
                    Divider()
                    StatColumn(
                        value = "${history.size}",
                        label = "مجموعة مسجلة",
                        accent = Palette.Blue,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // ---------- آخر التمارين ----------
        if (history.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("آخر التمارين", style = MaterialTheme.typography.titleMedium, color = Palette.Ink)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "الكل",
                        style = MaterialTheme.typography.labelMedium,
                        color = Palette.AccentDeep,
                        modifier = Modifier.clickable(onClick = onOpenHistory),
                    )
                }
            }
            items(history.take(3), key = { "recent_" + it.id }) { log ->
                val exercise = com.gymlog.nativeapp.data.ExerciseCatalog.all
                    .firstOrNull { it.id == log.exerciseId }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Palette.Surface)
                        .clickable { exercise?.let(onOpenExercise) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    EquipmentPhoto(
                        equipmentId = exercise?.equipmentId ?: "bodyweight_floor",
                        modifier = Modifier.size(56.dp),
                        compact = true,
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(log.exerciseNameAr, style = MaterialTheme.typography.titleMedium, color = Palette.Ink)
                        Text(
                            "${formatKg(log.weightKg)} × ${log.reps} عدة",
                            style = MaterialTheme.typography.labelMedium,
                            color = Palette.InkSoft,
                        )
                    }
                    Text(formatDate(log.createdAt), style = MaterialTheme.typography.labelSmall, color = Palette.InkFaint)
                }
            }
        }

        // ---------- قوالب ----------
        item {
            Text(
                "خطط التدريب",
                style = MaterialTheme.typography.titleMedium,
                color = Palette.Ink,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )
        }
        items(TemplateCatalog.all, key = { "tpl_" + it.id }) { template ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Palette.Surface)
                    .border(1.dp, Palette.Border, RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenTemplates)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(template.nameAr, style = MaterialTheme.typography.titleMedium, color = Palette.Ink)
                    Text(
                        template.descriptionAr,
                        style = MaterialTheme.typography.labelMedium,
                        color = Palette.InkFaint,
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

        // ---------- شعار ----------
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .height(86.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Palette.HeroStart, Palette.Surface, Palette.HeroStart),
                        ),
                    )
                    .border(1.dp, Palette.Accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "«كل تمرين يقرّبك",
                        style = MaterialTheme.typography.titleMedium,
                        color = Palette.Ink,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "من هدفك»",
                        style = MaterialTheme.typography.titleMedium,
                        color = Palette.Accent,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text("🏆", modifier = Modifier.align(Alignment.CenterStart), style = MaterialTheme.typography.headlineMedium)
            }
        }

        item {
            Text(
                text = "أداة تعليم وتتبّع فقط — ليست طبيبًا ولا مدربًا شخصيًا. أوقف التمرين عند الألم الحاد أو الدوخة.",
                style = MaterialTheme.typography.labelSmall,
                color = Palette.InkFaint,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun HomeHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🏋", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Gym",
                    style = MaterialTheme.typography.displaySmall,
                    color = Palette.Ink,
                    fontWeight = FontWeight.Black,
                )
                Text(
                    text = "Log",
                    style = MaterialTheme.typography.displaySmall,
                    color = Palette.Accent,
                    fontWeight = FontWeight.Black,
                )
            }
            Text(
                "تتبّع . تدرب . تطوّر",
                style = MaterialTheme.typography.labelSmall,
                color = Palette.InkFaint,
            )
        }
    }
}

@Composable
private fun NavTile(
    label: String,
    glyph: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Palette.SurfaceRaised)
            .border(1.dp, Palette.Border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(bg),
            contentAlignment = Alignment.Center,
        ) {
            Text(glyph, color = fg, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.width(10.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = Palette.Ink,
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun StatColumn(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Palette.InkFaint)
    }
}

@Composable
private fun Divider() {
    Box(
        Modifier
            .width(1.dp)
            .height(34.dp)
            .background(Palette.Border),
    )
}
