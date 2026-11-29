package com.gymlog.nativeapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

val GymTeal = Color(0xFF0F3D3E)
val GymTealLight = Color(0xFF2A6F6B)
val GymAmber = Color(0xFFE0A458)
val GymSand = Color(0xFFF6F1E7)
val GymInk = Color(0xFF1B1B1B)

/** لون العضلة المباشرة مقابل المساعدة — تمييز بصري مطلوب في المتطلبات. */
val PrimaryMuscleColor = Color(0xFFD9564A)
val SecondaryMuscleColor = Color(0xFF8FB8A8)
val SelectableMuscleColor = Color(0xFFD9D2C5)

private val LightColors = lightColorScheme(
    primary = GymTeal,
    onPrimary = Color.White,
    secondary = GymTealLight,
    tertiary = GymAmber,
    background = GymSand,
    surface = Color(0xFFFFFDF8),
    onSurface = GymInk,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7EC8BE),
    onPrimary = Color(0xFF04211F),
    secondary = Color(0xFF9FD8CB),
    tertiary = GymAmber,
    background = Color(0xFF111716),
    surface = Color(0xFF19201F),
)

private val GymTypography = Typography(
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
)

@Composable
fun GymLogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colors,
        typography = GymTypography,
        content = content,
    )
}
