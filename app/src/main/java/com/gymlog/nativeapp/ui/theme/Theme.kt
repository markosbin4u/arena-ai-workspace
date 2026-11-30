package com.gymlog.nativeapp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * هوية داكنة بلكنة حمراء — مبنية على المراجع البصرية التي اختارها المستخدم.
 * كل الألوان معرّفة هنا؛ لا توجد حزم ألوان أو أصول مستوردة.
 */
object Palette {
    val Background = Color(0xFF0B0B0D)
    val BackgroundDeep = Color(0xFF060607)
    val Surface = Color(0xFF141417)
    val SurfaceRaised = Color(0xFF1C1C21)
    val SurfaceSoft = Color(0xFF232329)
    val Border = Color(0xFF2B2B33)

    val Ink = Color(0xFFF5F5F7)
    val InkSoft = Color(0xFFB4B4BE)
    val InkFaint = Color(0xFF7A7A87)

    val Accent = Color(0xFFE01E2B)
    val AccentPressed = Color(0xFFB51722)
    val AccentSoft = Color(0xFF2A1216)
    val AccentDeep = Color(0xFFFF6B72)

    val Green = Color(0xFF37C978)
    val GreenSoft = Color(0xFF10281B)
    val Blue = Color(0xFF4D93F0)
    val BlueSoft = Color(0xFF101E2E)
    val Amber = Color(0xFFF0A93B)
    val AmberSoft = Color(0xFF2A1F0F)
    val Purple = Color(0xFF9B6BF0)

    /** تدرّج البطاقات البطلة (Hero). */
    val HeroStart = Color(0xFF2A0A0E)
    val HeroEnd = Color(0xFF0B0B0D)
}

val PrimaryMuscleColor = Color(0xFFE01E2B)
val SecondaryMuscleColor = Color(0xFF7A8290)
val SelectableMuscleColor = Color(0xFF3A3A44)

private val DarkColors = darkColorScheme(
    primary = Palette.Accent,
    onPrimary = Color.White,
    primaryContainer = Palette.AccentSoft,
    onPrimaryContainer = Palette.AccentDeep,
    secondary = Palette.Green,
    onSecondary = Color(0xFF04250F),
    secondaryContainer = Palette.GreenSoft,
    onSecondaryContainer = Palette.Green,
    tertiary = Palette.Blue,
    onTertiary = Color.White,
    tertiaryContainer = Palette.BlueSoft,
    onTertiaryContainer = Palette.Blue,
    background = Palette.Background,
    onBackground = Palette.Ink,
    surface = Palette.Surface,
    onSurface = Palette.Ink,
    surfaceVariant = Palette.SurfaceSoft,
    onSurfaceVariant = Palette.InkSoft,
    outline = Palette.Border,
    outlineVariant = Palette.Border,
    error = Color(0xFFFF6B72),
    errorContainer = Palette.AccentSoft,
    onErrorContainer = Palette.AccentDeep,
)

private val GymTypography = Typography(
    displaySmall = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 19.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium),
)

private val GymShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun GymLogTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = GymTypography,
        shapes = GymShapes,
        content = content,
    )
}
