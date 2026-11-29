package com.gymlog.nativeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gymlog.nativeapp.data.WorkoutViewModel
import com.gymlog.nativeapp.domain.Exercise
import com.gymlog.nativeapp.ui.screens.BodyMapScreen
import com.gymlog.nativeapp.ui.screens.ExerciseDetailScreen
import com.gymlog.nativeapp.ui.screens.HistoryScreen
import com.gymlog.nativeapp.ui.screens.HomeScreen
import com.gymlog.nativeapp.ui.screens.LibraryScreen
import com.gymlog.nativeapp.ui.screens.SettingsScreen
import com.gymlog.nativeapp.ui.theme.GymLogTheme

private enum class Screen {
    HOME, BODY, LIBRARY, HISTORY, SETTINGS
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
        runCatching { com.gymlog.nativeapp.data.ExerciseCatalog.get(it) }.getOrNull()
    }

    Scaffold(
        bottomBar = {
            if (openExercise == null) {
                NavigationBar(modifier = Modifier.testTag("bottom_nav")) {
                    NavItem("الرئيسية", Icons.Filled.Home, Screen.HOME, screen) { screen = it }
                    NavItem("الجسم", Icons.Filled.PlayArrow, Screen.BODY, screen) { screen = it }
                    NavItem("المكتبة", Icons.Filled.List, Screen.LIBRARY, screen) { screen = it }
                    NavItem("السجل", Icons.Filled.DateRange, Screen.HISTORY, screen) { screen = it }
                    NavItem("الإعدادات", Icons.Filled.Person, Screen.SETTINGS, screen) { screen = it }
                }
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
                onOpenExercise = { alt ->
                    detailStack = detailStack + alt.id
                    openExerciseId = alt.id
                },
            )
        } else {
            when (screen) {
                Screen.HOME -> HomeScreen(
                    viewModel = viewModel,
                    onOpenTemplates = { screen = Screen.LIBRARY },
                    modifier = modifier,
                )

                Screen.BODY -> BodyMapScreen(
                    viewModel = viewModel,
                    onExerciseClick = { exercise ->
                        detailStack = listOf(exercise.id)
                        openExerciseId = exercise.id
                    },
                    modifier = modifier,
                )

                Screen.LIBRARY -> LibraryScreen(
                    viewModel = viewModel,
                    onExerciseClick = { exercise ->
                        detailStack = listOf(exercise.id)
                        openExerciseId = exercise.id
                    },
                    modifier = modifier,
                )

                Screen.HISTORY -> HistoryScreen(viewModel = viewModel, modifier = modifier)
                Screen.SETTINGS -> SettingsScreen(viewModel = viewModel, modifier = modifier)
            }
        }
    }
}

@Composable
private fun RowScope.NavItem(
    label: String,
    icon: ImageVector,
    target: Screen,
    current: Screen,
    onClick: (Screen) -> Unit,
) {
    NavigationBarItem(
        selected = target == current,
        onClick = { onClick(target) },
        icon = { Icon(icon, contentDescription = label) },
        label = { Text(label, fontSize = 11.sp) },
    )
}
