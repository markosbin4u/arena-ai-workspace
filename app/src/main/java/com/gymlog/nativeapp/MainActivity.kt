package com.gymlog.nativeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymlog.nativeapp.data.ExerciseCatalog
import com.gymlog.nativeapp.data.WorkoutViewModel
import com.gymlog.nativeapp.domain.Exercise
import com.gymlog.nativeapp.ui.screens.BodyMapScreen
import com.gymlog.nativeapp.ui.screens.ExerciseDetailScreen
import com.gymlog.nativeapp.ui.screens.HistoryScreen
import com.gymlog.nativeapp.ui.screens.HomeScreen
import com.gymlog.nativeapp.ui.screens.LibraryScreen
import com.gymlog.nativeapp.ui.screens.SettingsScreen
import com.gymlog.nativeapp.ui.theme.GymLogTheme
import com.gymlog.nativeapp.ui.theme.Palette

private enum class Screen(val label: String, val icon: String) {
    HOME("الرئيسية", "⌂"),
    BODY("الجسم", "◉"),
    LIBRARY("المكتبة", "▤"),
    HISTORY("السجل", "▦"),
    SETTINGS("الإعدادات", "☰"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GymLogTheme {
                GymLogApp()
            }
        }
    }
}

@Composable
fun GymLogApp(viewModel: WorkoutViewModel = viewModel()) {
    var screen by rememberSaveable { mutableStateOf(Screen.BODY) }
    var openExerciseId by rememberSaveable { mutableStateOf<String?>(null) }
    var detailStack by remember { mutableStateOf(listOf<String>()) }

    val openExercise: Exercise? = openExerciseId?.let {
        runCatching { ExerciseCatalog.get(it) }.getOrNull()
    }

    val openDetail: (Exercise) -> Unit = { exercise ->
        detailStack = if (detailStack.isEmpty()) listOf(exercise.id) else detailStack + exercise.id
        openExerciseId = exercise.id
    }

    Scaffold(
        containerColor = Palette.Background,
        bottomBar = {
            if (openExercise == null) {
                BottomBar(current = screen, onSelect = { screen = it })
            }
        },
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        if (openExercise != null) {
            ExerciseDetailScreen(
                viewModel = viewModel,
                exercise = openExercise,
                onBack = {
                    detailStack = detailStack.dropLast(1)
                    openExerciseId = detailStack.lastOrNull()
                },
                onOpenExercise = { alt -> openDetail(alt) },
            )
        } else {
            when (screen) {
                Screen.HOME -> HomeScreen(
                    viewModel = viewModel,
                    onOpenTemplates = { screen = Screen.LIBRARY },
                    onOpenExercise = openDetail,
                    onOpenBodyMap = { screen = Screen.BODY },
                    onOpenLibrary = { screen = Screen.LIBRARY },
                    onOpenHistory = { screen = Screen.HISTORY },
                    modifier = modifier,
                )

                Screen.BODY -> BodyMapScreen(
                    viewModel = viewModel,
                    onExerciseClick = openDetail,
                    modifier = modifier,
                )

                Screen.LIBRARY -> LibraryScreen(
                    viewModel = viewModel,
                    onExerciseClick = openDetail,
                    modifier = modifier,
                )

                Screen.HISTORY -> HistoryScreen(viewModel = viewModel, modifier = modifier)
                Screen.SETTINGS -> SettingsScreen(viewModel = viewModel, modifier = modifier)
            }
        }
    }
}

@Composable
private fun BottomBar(current: Screen, onSelect: (Screen) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Palette.SurfaceRaised)
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("bottom_nav"),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Screen.entries.forEach { entry ->
            val active = entry == current
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (active) Palette.AccentSoft else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable { onSelect(entry) }
                    .padding(vertical = 7.dp)
                    .testTag("nav_${entry.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = entry.icon,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (active) Palette.Accent else Palette.InkFaint,
                )
                Box(Modifier.height(2.dp))
                Text(
                    text = entry.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) Palette.AccentDeep else Palette.InkFaint,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}
